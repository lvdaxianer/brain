package com.calendartodo.infrastructure.persistence.repository;

import com.calendartodo.domain.entity.Note;
import com.calendartodo.domain.repository.NoteRepository;
import com.calendartodo.infrastructure.persistence.NoteMapper;
import com.calendartodo.infrastructure.persistence.converter.NoteConverter;
import com.calendartodo.infrastructure.persistence.entity.NoteEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Note 仓储实现类
 * 实现 Domain 层定义的 NoteRepository 接口
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Repository
@RequiredArgsConstructor
public class NoteRepositoryImpl implements NoteRepository {

    private final NoteMapper noteMapper;

    @Override
    public Optional<Note> findById(UUID id) {
        NoteEntity entity = noteMapper.selectById(id);
        return Optional.ofNullable(NoteConverter.toDomain(entity));
    }

    @Override
    public List<Note> findByUserId(UUID userId) {
        List<NoteEntity> entities = noteMapper.findByUserId(userId);
        return entities.stream()
                .map(NoteConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Note> findByUserIdAndDate(UUID userId, LocalDate date) {
        List<NoteEntity> entities = noteMapper.findByUserIdAndDate(userId, date);
        return entities.stream()
                .map(NoteConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Note> searchByKeyword(UUID userId, String keyword) {
        List<NoteEntity> entities = noteMapper.searchByKeyword(userId, keyword);
        return entities.stream()
                .map(NoteConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Note save(Note note) {
        NoteEntity entity = NoteConverter.toEntity(note);
        noteMapper.insert(entity);
        return note;
    }

    @Override
    public Note update(Note note) {
        NoteEntity entity = NoteConverter.toEntity(note);
        noteMapper.updateById(entity);
        return note;
    }

    @Override
    public void deleteById(UUID id) {
        noteMapper.deleteById(id);
    }
}