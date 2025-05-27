package org.example.livehub.controller;

import lombok.RequiredArgsConstructor;
import org.example.livehub.dto.request.ChatDto;
import org.example.livehub.dto.response.ChatMessageDto;
import org.example.livehub.service.StreamInfoService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class ChatController {
    private final StreamInfoService streamInfoService;

    @MessageMapping("/chat/send/{chatRoomId}")
    @SendTo("/topic/chat/{chatRoomId}")
    public ChatMessageDto sendMsg(ChatDto data, @DestinationVariable Long chatRoomId){
        return ChatMessageDto.builder().message(data.getMessage()).userName(data.getUserName()).build();
    }

    @MessageMapping("/chat/enter/{chatRoomId}")
    @SendTo("/topic/chat/{chatRoomId}")
    public ChatMessageDto enterChat(@DestinationVariable int chatRoomId, ChatDto data) {
        streamInfoService.incrementViewCount(chatRoomId);
        return ChatMessageDto.builder().message(data.getMessage()).userName(data.getUserName()).build();
    }

    @PostMapping("/chatting/leave/{id}")
    public void leaveChat(@PathVariable int id) {
        streamInfoService.decrementViewCount(id);
    }
}
