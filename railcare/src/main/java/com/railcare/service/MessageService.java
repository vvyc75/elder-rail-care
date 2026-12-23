package com.railcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.railcare.entity.Message;
import com.railcare.mapper.MessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageMapper mapper;

    /**
     * 写入一条家属消息。
     * TODO 接入微信订阅消息：拿到 openid 后调用 subscribeMessage.send，
     * 失败降级短信（此处仅落库，留给后续实验扩展）。
     */
    public void push(String openid, String orderNo, String title, String content, int level) {
        if (openid == null || openid.isBlank()) {
            return;
        }
        Message m = new Message();
        m.setReceiverOpenid(openid);
        m.setOrderNo(orderNo);
        m.setTitle(title);
        m.setContent(content);
        m.setLevel(level);
        m.setReadFlag(0);
        mapper.insert(m);
    }

    public List<Message> list(String openid) {
        return mapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverOpenid, openid)
                .orderByDesc(Message::getLevel)
                .orderByDesc(Message::getCreatedAt));
    }

    public long unread(String openid) {
        return mapper.selectCount(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverOpenid, openid)
                .eq(Message::getReadFlag, 0));
    }

    public void markRead(Long id) {
        Message m = mapper.selectById(id);
        if (m != null) {
            m.setReadFlag(1);
            mapper.updateById(m);
        }
    }
}
