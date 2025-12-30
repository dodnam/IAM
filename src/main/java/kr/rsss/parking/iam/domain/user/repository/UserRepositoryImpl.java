package kr.rsss.parking.iam.domain.user.repository;

import kr.rsss.parking.iam.domain.user.demand.UserCreateDemand;
import kr.rsss.parking.iam.domain.user.demand.UserListDemand;
import kr.rsss.parking.iam.domain.user.demand.UserPatchDemand;
import kr.rsss.parking.iam.domain.user.dto.UserDto;
import kr.rsss.parking.iam.domain.user.entity.UserEntity;
import kr.rsss.parking.iam.global.commons.U;
import kr.rsss.parking.iam.global.domain.utils.Password;
import kr.rsss.parking.iam.global.domain.utils.RecordMapping;
import kr.rsss.parking.iam.global.repository.utils.ColumnCrypto;
import kr.rsss.parking.iam.global.repository.utils.DataLoader;
import kr.rsss.parking.iam.global.repository.utils.paging.PageOrder;
import kr.rsss.parking.iam.global.result.EndResults;
import kr.rsss.parking.iam.global.result.data.PageData;
import kr.rsss.parking.iam.global.result.exception.ResultException;
import kr.rsss.parking.iam.jooq.generated.iam.enums.UserStatus;
import kr.rsss.parking.iam.jooq.generated.iam.tables.User;
import kr.rsss.parking.iam.jooq.generated.iam.tables.records.UserRecord;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.impl.DAOImpl;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class UserRepositoryImpl extends DAOImpl<UserRecord, UserEntity, String> implements UserRepository {
    private final ColumnCrypto cc;
    private static final User u = User.USER;
    private final DSLContext dsl;

    protected UserRepositoryImpl(ColumnCrypto cc, DSLContext dsl) {
        super(User.USER, UserEntity.class, dsl.configuration());
        this.cc = cc;
        this.dsl = dsl;
    }

    @Override
    public Optional<UserEntity> findByUsername(String username) {
        Condition condition = u.USERNAME.eq(username);
        return dsl
                .selectFrom(u)
                .where(condition)
                .fetchOptionalInto(UserEntity.class);
    }

    @Override
    public Optional<UserDto> findByUserId(Integer userId) {
        Condition condition = u.USER_ID.eq(userId);
        return dsl
                .selectFrom(u)
                .where(condition)
                .fetchOptionalInto(UserDto.class);
    }

    @Override
    public Optional<UserEntity> findUserById(String id) {
        Condition condition = u.ID.eq(id);
        return dsl
                .selectFrom(u)
                .where(condition)
                .fetchOptionalInto(UserEntity.class);
    }

    @Override
    public PageData<UserEntity> listUsers(UserListDemand demand) {
        Condition condition = u.REMOVED.ne(U.TRUE);
        List<PageOrder> orders = PageOrder.buildPageOrders(demand.getSort());
        return new DataLoader<UserEntity>(dsl, demand.getPage(), demand.getSize(), orders)
                .select(dsl.select()
                        .from(u)
                )
                .where(() -> getListCondition(condition, demand))
                .orderBy((name) -> switch (name) {
                    case "id" -> u.ID;
                    case "name" -> u.NAME;
                    case "created" -> u.CREATED;
                    default -> null;
                })
                .loadData(RecordMapping::toUserEntity);
    }

    private Condition getListCondition(Condition condition, UserListDemand demand) {
        if (U.isNotBlank(demand.getName())) {
            condition = condition.and(u.NAME.like(U.toLikePattern(demand.getName())));
        }

        if (U.isNotBlank(demand.getUsername())) {
            condition = condition.and(u.USERNAME.eq(demand.getUsername()));
        }

        if (demand.getStatus() != null) {
            condition = condition.and(u.STATUS.eq(U.toJooqEnum(UserStatus.class, demand.getStatus())));
        }

        return condition;
    }

    @Override
    public UserDto createUser(UserCreateDemand demand) {
        LocalDateTime now = LocalDateTime.now();
        Password password = Password.of(demand.getPassword(), now, cc.getKey());
        UserRecord record = ctx().newRecord(u, new UserEntity(demand, password));
        record.insert();
        return findByUserId(record.getUserId()).orElseThrow(() -> new ResultException(EndResults.NOT_FOUND));
    }

    @Override
    public Optional<UserEntity> patchUser(UserPatchDemand demand, String id) {
        UserEntity entity = findById(id);
        if (entity == null || entity.isRemoved()) {
            throw new ResultException(EndResults.USER_NOT_EXISTED);
        }
        entity.update(demand);
        update(entity);
        return findUserById(entity.getId());
    }


    @Override
    public void deleteUserById(String id) {
        UserEntity entity = findById(id);
        if (entity == null || entity.isRemoved()) {
            throw new ResultException(EndResults.USER_NOT_EXISTED);
        }
        entity.delete();
        update(entity);
    }

    @Override
    public boolean isUsernameDuplicated(String username) {
        return dsl.fetchExists(dsl.selectOne().from(u)
                .where(DSL.field("BINARY {0}", u.USERNAME).eq(username))
        );
    }


    @Override
    public String getId(UserEntity user) {
        return user.getId();
    }
}
