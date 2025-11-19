package kr.rsss.parking.iam.domain.global.domain.security;

import kr.rsss.parking.iam.domain.global.commons.U;
import kr.rsss.parking.iam.domain.global.utils.tag.ActionTag;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 주체의 신원을 나타내는 식별 정보
 * <p>
 * 사용자의 인증 정보와 권한 정보를 포함한다.
 */
@Builder
@EqualsAndHashCode
@Getter
public class Principal implements UserDetails {

    @NonNull
    private final String token;

    @NonNull
    private final String uid;

    @NonNull
    private final Integer userId;

    @NonNull
    private final String id;

    @NonNull
    private final String name;

    private boolean unlimited;

    /**
     * 초기화
     * <p>
     * 권한을 내부에서 캐싱하기 위해 생성 직후 반드시 호출해야 한다.
     *
     * @return 현재의 {@code Principal} 인스턴스
     */
    public Principal init() {
        return this;
    }

    public boolean isMe(Integer userId) {
        return U.eq(this.userId, userId);
    }

    public boolean isNotAuthenticated() {
        return U.isBlank(token);
    }

    public ActionTag toActionTag(LocalDateTime acted) {
        return ActionTag.builder().uid(uid).id(userId).name(name).acted(acted).build();
    }

    public ActionTag toActionTag() {
        return toActionTag(LocalDateTime.now());
    }

    @Override
    public String toString() {
        return U.toFullJson(this);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null;
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return id;
    }
}

