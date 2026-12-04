package com.example.session3.service;

import com.example.session3.dto.OrderHotelRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class HotelService {
    private final ChatModel chatModel;

    public OrderHotelRecord getOrderHotelRecord(String userMessage) {
        BeanOutputConverter<OrderHotelRecord> converter = new BeanOutputConverter<>(OrderHotelRecord.class);

        String template = """
                Bạn là trợ lý AI, hãy phân tích yêu cầu đặt phòng khách sạn sau và trả về kết quả JSON
                Sử dụng theo chỉ dẫn định dạng
                Dữ liệu duration bao gồm thời gian tính cả ngày và đêm 
               
                Yêu cầu đặt phòng:
                {rawText}
                
                Chỉ dẫn định dạng:
                {formatInstructions}
                """;
        Prompt prompt = new PromptTemplate(template).create(Map.of(
                "rawText",userMessage,
                "formatInstructions",converter.getFormat()
        ));

        String json = chatModel.call(prompt).getResult().getOutput().getText();
        OrderHotelRecord obj = converter.convert(json);

        if(obj.customerName().isBlank()){
            throw new IllegalArgumentException("Chưa có tên khách hàng");
        }
        if(obj.address().isBlank()){
            throw new IllegalArgumentException("Chưa có địa chỉ khách hàng");
        }
        if(obj.phone().isBlank()){
            throw new IllegalArgumentException("Chưa có số điện thoại khách hàng");
        }
        if (obj.roomType().isBlank()) {
            throw new IllegalArgumentException("Chưa có loại phòng khách sạn");
        }
        if (obj.duration().isBlank()) {
            throw new IllegalArgumentException("Chưa có thời gian lưu trú");
        }
        if (obj.receiveRoomDate() == null) {
            throw new IllegalArgumentException("Chưa có ngày nhận phòng");
        }
        if (obj.hotelName().isBlank()) {
            throw new IllegalArgumentException("Chưa có tên khách sạn");
        }
//        if (obj.duration().isBlank() || !obj.duration().matches("\\d+ ngày \\d+ đêm")) {
//            throw new IllegalArgumentException("Dữ liệu duration không hợp lệ, phải có định dạng 'X ngày Y đêm'");
//        }
        if (obj.receiveRoomDate().isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("Ngày nhận phòng không được trước ngày hiện tại");
        }
        if (obj.receiveRoomDate().isAfter(java.time.LocalDate.now().plusYears(1))) {
            throw new IllegalArgumentException("Ngày nhận phòng không được quá 1 năm kể từ ngày hiện tại");
        }
        if (obj.hotelName().length() > 100) {
            throw new IllegalArgumentException("Tên khách sạn không được vượt quá 100 ký tự");
        }
        if (obj.hotelName().length() < 10) {
            throw new IllegalArgumentException("Tên khách sạn không được ít hơn 10 ký tự");
        }
        return obj;
    }
}
