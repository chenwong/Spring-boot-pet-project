package com.example.demo.repository;

import com.example.demo.model.InfoPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InfoPostRepository extends JpaRepository<InfoPost, Long> {

    // 查询未删除的动态，按时间倒序
    Page<InfoPost> findByDeletedOrderByCreateTimeDesc(Integer deleted, Pageable pageable);

    // 根据用户查询
    List<InfoPost> findByUserIdAndDeletedOrderByCreateTimeDesc(Long userId, Integer deleted);

    // 根据话题查询
    Page<InfoPost> findByTopicAndDeletedOrderByCreateTimeDesc(String topic, Integer deleted, Pageable pageable);
}
