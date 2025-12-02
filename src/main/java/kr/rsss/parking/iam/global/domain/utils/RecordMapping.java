package kr.rsss.parking.iam.global.domain.utils;

import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import kr.rsss.parking.iam.domain.user.enums.UserStatus;
import kr.rsss.parking.iam.global.commons.U;
import kr.rsss.parking.iam.jooq.generated.iam.tables.User;
import lombok.NonNull;
import org.jooq.Record;

public class RecordMapping {
    private static final User u = User.USER;

    public static UserEntity toUserEntity(@NonNull final Record record) {
        return UserEntity.builder()
                .id(record.get(u.ID))
                .username(record.get(u.USERNAME))
                .name(record.get(u.NAME))
                .status(UserStatus.valueOf(record.get(u.STATUS).toString()))
                .created(record.get(u.CREATED))
                .modified(record.get(u.MODIFIED))
                .removed(U.bytesToBoolean(record.get(u.REMOVED)))
                .build();
    }
}
