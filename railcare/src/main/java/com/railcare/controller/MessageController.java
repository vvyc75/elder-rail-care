package com.railcare.controller;

import com.railcare.common.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.railcare.entity.Message;
import com.railcare.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "家属端-消息通知")
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    public Result<List<Message>> list(@RequestParam String openid) {
        return Result.ok(messageService.list(openid));
    }

    @GetMapping("/unread-count")
    public Result<Long> unread(@RequestParam String openid) {
        return Result.ok(messageService.unread(openid));
    }

    @PostMapping("/{id}/read")
    public Result<Void> read(@PathVariable Long id) {
        messageService.markRead(id);
        return Result.ok();
    }
}
