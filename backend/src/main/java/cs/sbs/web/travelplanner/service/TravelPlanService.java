package cs.sbs.web.travelplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import cs.sbs.web.travelplanner.model.dto.BudgetOverviewDTO;
import cs.sbs.web.travelplanner.model.dto.PlanDetailDTO;
import cs.sbs.web.travelplanner.model.entity.*;
import cs.sbs.web.travelplanner.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TravelPlanService {

    private final TravelPlanRepository travelPlanRepository;
    private final PlanDayRepository planDayRepository;
    private final PlanItemRepository planItemRepository;
    private final CollaboratorRepository collaboratorRepository;
    private final UserRepository userRepository;
    private final AIService aiService;

    @Transactional
    public TravelPlan generatePlan(String userInput, Long userId) {
        JsonNode aiJson = aiService.generatePlan(userInput);

        TravelPlan plan = TravelPlan.builder()
                .title(aiJson.has("title") ? aiJson.get("title").asText() : null)
                .destination(aiJson.get("destination").asText())
                .days(aiJson.get("days").asInt())
                .budget(aiJson.has("totalBudget") ? BigDecimal.valueOf(aiJson.get("totalBudget").asDouble()) : null)
                .rawInput(userInput)
                .aiResponse(aiJson.toString())
                .userId(userId)
                .status("COMPLETED")
                .build();
        plan = travelPlanRepository.save(plan);

        JsonNode schedule = aiJson.get("schedule");
        if (schedule != null && schedule.isArray()) {
            for (JsonNode dayNode : schedule) {
                PlanDay day = PlanDay.builder()
                        .planId(plan.getId())
                        .dayNumber(dayNode.get("day").asInt())
                        .theme(dayNode.has("theme") ? dayNode.get("theme").asText() : null)
                        .build();
                day = planDayRepository.save(day);

                JsonNode items = dayNode.get("items");
                if (items != null && items.isArray()) {
                    int order = 0;
                    for (JsonNode itemNode : items) {
                        PlanItem item = PlanItem.builder()
                                .dayId(day.getId())
                                .timeSlot(itemNode.has("timeSlot") ? itemNode.get("timeSlot").asText() : null)
                                .activity(itemNode.get("activity").asText())
                                .locationName(itemNode.has("location") ? itemNode.get("location").asText() : null)
                                .latitude(itemNode.has("latitude") ? itemNode.get("latitude").asDouble() : null)
                                .longitude(itemNode.has("longitude") ? itemNode.get("longitude").asDouble() : null)
                                .notes(itemNode.has("notes") ? itemNode.get("notes").asText() : null)
                                .estimatedCost(itemNode.has("estimatedCost") ? BigDecimal.valueOf(itemNode.get("estimatedCost").asDouble()) : null)
                                .sortOrder(order++)
                                .build();
                        planItemRepository.save(item);
                    }
                }
            }
        }

        return plan;
    }

    public PlanDetailDTO getPlanDetail(Long planId) {
        TravelPlan plan = travelPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        String ownerName = userRepository.findById(plan.getUserId())
                .map(User::getUsername)
                .orElse("Unknown");

        List<PlanDay> days = planDayRepository.findByPlanIdOrderByDayNumberAsc(planId);
        List<Long> dayIds = days.stream().map(PlanDay::getId).toList();
        List<PlanItem> allItems = planItemRepository.findByDayIdIn(dayIds);
        Map<Long, List<PlanItem>> itemsByDay = allItems.stream()
                .collect(Collectors.groupingBy(PlanItem::getDayId));

        List<PlanDetailDTO.DayDTO> dayDTOs = days.stream().map(day -> {
            List<PlanItem> dayItems = itemsByDay.getOrDefault(day.getId(), Collections.emptyList());
            List<PlanDetailDTO.ItemDTO> itemDTOs = dayItems.stream()
                    .sorted(Comparator.comparingInt(PlanItem::getSortOrder))
                    .map(item -> PlanDetailDTO.ItemDTO.builder()
                            .id(item.getId())
                            .timeSlot(item.getTimeSlot())
                            .activity(item.getActivity())
                            .locationName(item.getLocationName())
                            .latitude(item.getLatitude())
                            .longitude(item.getLongitude())
                            .notes(item.getNotes())
                            .estimatedCost(item.getEstimatedCost())
                            .actualCost(item.getActualCost())
                            .build())
                    .toList();
            return PlanDetailDTO.DayDTO.builder()
                    .id(day.getId())
                    .dayNumber(day.getDayNumber())
                    .theme(day.getTheme())
                    .notes(day.getNotes())
                    .items(itemDTOs)
                    .build();
        }).toList();

        List<PlanCollaborator> collabs = collaboratorRepository.findByPlanId(planId);
        List<PlanDetailDTO.CollaboratorDTO> collabDTOs = collabs.stream().map(c -> {
            String uname = userRepository.findById(c.getUserId())
                    .map(User::getUsername)
                    .orElse("Unknown");
            return PlanDetailDTO.CollaboratorDTO.builder()
                    .userId(c.getUserId())
                    .username(uname)
                    .role(c.getRole())
                    .build();
        }).toList();

        return PlanDetailDTO.builder()
                .id(plan.getId())
                .title(plan.getTitle())
                .destination(plan.getDestination())
                .days(plan.getDays())
                .budget(plan.getBudget())
                .rawInput(plan.getRawInput())
                .status(plan.getStatus())
                .ownerName(ownerName)
                .schedule(dayDTOs)
                .collaborators(collabDTOs)
                .build();
    }

    @Transactional
    public PlanItem addItem(Long dayId, String timeSlot, String activity,
                            String locationName, Double lat, Double lng,
                            String notes, BigDecimal estimatedCost) {
        // Get max sort order
        List<PlanItem> existing = planItemRepository.findByDayIdOrderBySortOrderAsc(dayId);
        int maxOrder = existing.stream().mapToInt(PlanItem::getSortOrder).max().orElse(-1);

        PlanItem item = PlanItem.builder()
                .dayId(dayId)
                .timeSlot(timeSlot)
                .activity(activity)
                .locationName(locationName)
                .latitude(lat)
                .longitude(lng)
                .notes(notes)
                .estimatedCost(estimatedCost)
                .sortOrder(maxOrder + 1)
                .build();
        return planItemRepository.save(item);
    }

    @Transactional
    public PlanItem updateItem(Long itemId, String timeSlot, String activity,
                               String locationName, Double lat, Double lng,
                               String notes, BigDecimal estimatedCost, BigDecimal actualCost) {
        PlanItem item = planItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));

        if (timeSlot != null) item.setTimeSlot(timeSlot);
        if (activity != null) item.setActivity(activity);
        if (locationName != null) item.setLocationName(locationName);
        if (lat != null) item.setLatitude(lat);
        if (lng != null) item.setLongitude(lng);
        if (notes != null) item.setNotes(notes);
        if (estimatedCost != null) item.setEstimatedCost(estimatedCost);
        if (actualCost != null) item.setActualCost(actualCost);

        return planItemRepository.save(item);
    }

    @Transactional
    public void deleteItem(Long itemId) {
        planItemRepository.deleteById(itemId);
    }

    public BudgetOverviewDTO getBudgetOverview(Long planId) {
        TravelPlan plan = travelPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        List<PlanDay> days = planDayRepository.findByPlanIdOrderByDayNumberAsc(planId);
        List<Long> dayIds = days.stream().map(PlanDay::getId).toList();
        List<PlanItem> allItems = planItemRepository.findByDayIdIn(dayIds);

        Map<Integer, List<PlanItem>> itemsByDayNum = allItems.stream()
                .collect(Collectors.groupingBy(
                    item -> days.stream().filter(d -> d.getId().equals(item.getDayId())).findFirst()
                        .map(PlanDay::getDayNumber).orElse(0)
                ));

        BigDecimal totalEstimated = allItems.stream()
                .map(i -> i.getEstimatedCost() != null ? i.getEstimatedCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalActual = allItems.stream()
                .map(i -> i.getActualCost() != null ? i.getActualCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<Integer, BudgetOverviewDTO.DayBudget> byDay = new LinkedHashMap<>();
        for (PlanDay day : days) {
            List<PlanItem> dayItems = itemsByDayNum.getOrDefault(day.getDayNumber(), Collections.emptyList());
            byDay.put(day.getDayNumber(), BudgetOverviewDTO.DayBudget.builder()
                    .theme(day.getTheme())
                    .estimated(dayItems.stream().map(i -> i.getEstimatedCost() != null ? i.getEstimatedCost() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add))
                    .actual(dayItems.stream().map(i -> i.getActualCost() != null ? i.getActualCost() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add))
                    .build());
        }

        // Categorize by timeSlot
        Map<String, List<PlanItem>> byTimeSlot = allItems.stream()
                .collect(Collectors.groupingBy(
                    i -> i.getTimeSlot() != null ? i.getTimeSlot() : "其他",
                    LinkedHashMap::new, Collectors.toList()
                ));

        List<BudgetOverviewDTO.CategoryBudget> byCategory = byTimeSlot.entrySet().stream()
                .map(e -> BudgetOverviewDTO.CategoryBudget.builder()
                        .category(e.getKey())
                        .estimated(e.getValue().stream()
                                .map(i -> i.getEstimatedCost() != null ? i.getEstimatedCost() : BigDecimal.ZERO)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))
                        .actual(e.getValue().stream()
                                .map(i -> i.getActualCost() != null ? i.getActualCost() : BigDecimal.ZERO)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))
                        .build())
                .toList();

        return BudgetOverviewDTO.builder()
                .totalEstimated(totalEstimated)
                .totalActual(totalActual)
                .byDay(byDay)
                .byCategory(byCategory)
                .build();
    }

    public void checkAccess(Long planId, Long userId) {
        TravelPlan plan = travelPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        if (!plan.getUserId().equals(userId) &&
            !collaboratorRepository.existsByPlanIdAndUserId(planId, userId)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied");
        }
    }
}
