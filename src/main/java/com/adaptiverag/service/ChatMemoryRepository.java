package com.adaptiverag.service;

import com.adaptiverag.model.ChatSessionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatMemoryRepository extends MongoRepository<ChatSessionRecord, String> {
}
