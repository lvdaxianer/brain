package com.calendartodo.infrastructure.persistence.repository;

import com.calendartodo.domain.entity.Tag;
import com.calendartodo.domain.repository.TagRepository;
import com.calendartodo.infrastructure.persistence.TagMapper;
import com.calendartodo.infrastructure.persistence.converter.TagConverter;
import com.calendartodo.infrastructure.persistence.entity.TagEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Tag 仓储实现类
 * 实现 Domain 层定义的 TagRepository 接口
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Repository
@RequiredArgsConstructor
public class TagRepositoryImpl implements TagRepository {

    private final TagMapper tagMapper;

    @Override
    public Optional<Tag> findById(UUID id) {
        TagEntity entity = tagMapper.selectById(id);
        return Optional.ofNullable(TagConverter.toDomain(entity));
    }

    @Override
    public List<Tag> findByIdInAndUserId(List<UUID> ids, UUID userId) {
        List<TagEntity> entities = tagMapper.findByIdInAndUserId(ids, userId);
        return entities.stream()
                .map(TagConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Tag> findByUserIdAndDeletedAtIsNull(UUID userId) {
        List<TagEntity> entities = tagMapper.findByUserIdAndDeletedAtIsNull(userId);
        return entities.stream()
                .map(TagConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Tag save(Tag tag) {
        TagEntity entity = TagConverter.toEntity(tag);
        tagMapper.insert(entity);
        return tag;
    }

    @Override
    public Tag update(Tag tag) {
        TagEntity entity = TagConverter.toEntity(tag);
        tagMapper.updateById(entity);
        return tag;
    }

    @Override
    public void deleteById(UUID id) {
        tagMapper.deleteById(id);
    }
}