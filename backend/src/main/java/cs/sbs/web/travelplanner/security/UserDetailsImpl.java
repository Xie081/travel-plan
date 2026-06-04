package cs.sbs.web.travelplanner.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

@Getter
public class UserDetailsImpl extends User {

    private final Long userId;
    private final String username;

    public UserDetailsImpl(Long userId, String username, String password,
                           Collection<? extends GrantedAuthority> authorities) {
        super(userId.toString(), password, authorities);
        this.userId = userId;
        this.username = username;
    }
}
