package com.example.demo.service;

import com.example.demo.dto.InfoPostRequest;
import com.example.demo.dto.InfoPostVO;
import com.example.demo.dto.PageResult;
import com.example.demo.exception.BusinessException;
import com.example.demo.model.InfoPost;
import com.example.demo.repository.InfoPostRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InfoPostServiceImpl implements InfoPostService {

    @Autowired
    private InfoPostRepository infoPostRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(InfoPostRequest request, Long userId) {
        InfoPost post = new InfoPost();
        post.setUserId(userId);
        post.setContent(request.getContent());
//        post.setTopic(request.getTopic());
//        post.setImages(request.getImages());
        post.setDeleted(0);

        infoPostRepository.save(post);
        return post.getId();
    }

//    @Override
//    public com.example.demo.dto.PageResult<InfoPostVO> getList(int page, int size) {
//        Pageable pageable = PageRequest.of(page - 1, size);
//        Page<InfoPost> postPage = infoPostRepository.findByDeletedOrderByCreateTimeDesc(0, pageable);
//
//        List<InfoPostVO> voList = postPage.getContent().stream()
//                .map(this::convertToVO)
//                .collect(Collectors.toList());
//
//        return new com.example.demo.dto.PageResult<>(postPage.getTotalElements(), voList);
//    }
//
//    @Override
//    public com.example.demo.dto.PageResult<InfoPostVO> getUserPosts(Long userId, int page, int size) {
//        Pageable pageable = PageRequest.of(page - 1, size);
//        Page<InfoPost> postPage = infoPostRepository.findByUserIdAndDeletedOrderByCreateTimeDesc(userId, 0, pageable);
//
//        List<InfoPostVO> voList = postPage.getContent().stream()
//                .map(this::convertToVO)
//                .collect(Collectors.toList());
//
//        return new com.example.demo.dto.PageResult<>(postPage.getTotalElements(), voList);
//    }

    @Override
    @Transactional
    public void delete(Long postId, Long userId) {
        InfoPost post = infoPostRepository.findById(postId)
                .orElseThrow(() -> new BusinessException("动态不存在"));

        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("无权删除");
        }

        post.setDeleted(1);
        infoPostRepository.save(post);
    }

    private InfoPostVO convertToVO(InfoPost post) {
        InfoPostVO vo = new InfoPostVO();
        BeanUtils.copyProperties(post, vo);

        // 查询用户信息
        userRepository.findById(post.getUserId()).ifPresent(user -> {
            vo.setUsername(user.getUsername());
        });

        vo.setCreateTime(formatTime(post.getCreateTime()));

        return vo;
    }

    private String formatTime(LocalDateTime time) {
        return time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

}