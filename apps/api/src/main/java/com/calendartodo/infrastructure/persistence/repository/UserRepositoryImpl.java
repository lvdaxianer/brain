package com.calendartodo.infrastructure.persistence.repository;

import com.calendartodo.domain.entity.User;
import com.calendartodo.domain.repository.UserRepository;
import com.calendartodo.infrastructure.persistence.UserMapper;
import com.calendartodo.infrastructure.persistence.converter.UserConverter;
import com.calendartodo.infrastructure.persistence.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * User 仓储实现类
 * 实现 Domain 层定义的 UserRepository 接口
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;

    @Override
    public Optional<User> findById(UUID id) {
        UserEntity entity = userMapper.findById(id.toString());
        return Optional.ofNullable(UserConverter.toDomain(entity));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        UserEntity entity = userMapper.findByEmail(email);
        return Optional.ofNullable(UserConverter.toDomain(entity));
    }

    @Override
    public User save(User user) {
        UserEntity entity = UserConverter.toEntity(user);
        userMapper.insert(entity);
        return user;
    }

    @Override
    public User update(User user) {
        UserEntity entity = UserConverter.toEntity(user);
        userMapper.updateById(entity);
        return user;
    }

    @Override
    public void deleteById(UUID id) {
        userMapper.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userMapper.existsByEmail(email) > 0;
    }
}