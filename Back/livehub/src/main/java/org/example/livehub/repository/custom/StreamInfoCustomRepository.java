package org.example.livehub.repository.custom;

import org.example.livehub.dto.request.StreamInfoListDto;
import org.example.livehub.entity.StreamInfo;
import org.springframework.data.domain.Page;

public interface StreamInfoCustomRepository {
    public Page<StreamInfo> findAll(StreamInfoListDto streamInfoListDto);
}
