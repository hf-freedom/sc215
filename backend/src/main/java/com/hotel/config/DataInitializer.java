package com.hotel.config;

import com.hotel.model.*;
import com.hotel.service.RoomService;
import com.hotel.service.RoomTypeService;
import com.hotel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoomTypeService roomTypeService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        RoomType standard = new RoomType();
        standard.setName("标准间");
        standard.setDescription("双床，25平米，配备基本设施");
        standard.setBasePrice(new BigDecimal("299"));
        standard.setCapacity(2);
        standard.setBedCount(2);
        standard.setBedType("单人床");
        roomTypeService.create(standard);

        RoomType deluxe = new RoomType();
        deluxe.setName("豪华间");
        deluxe.setDescription("大床，35平米，配备高档设施");
        deluxe.setBasePrice(new BigDecimal("499"));
        deluxe.setCapacity(2);
        deluxe.setBedCount(1);
        deluxe.setBedType("大床");
        roomTypeService.create(deluxe);

        RoomType suite = new RoomType();
        suite.setName("套房");
        suite.setDescription("一室一厅，50平米，豪华装修");
        suite.setBasePrice(new BigDecimal("899"));
        suite.setCapacity(4);
        suite.setBedCount(2);
        suite.setBedType("大床");
        roomTypeService.create(suite);

        String[] floors = {"1", "2", "3"};
        String[] roomNumbers = {"01", "02", "03", "04", "05"};
        Long[] typeIds = {1L, 2L, 3L};

        int typeIndex = 0;
        for (String floor : floors) {
            for (String num : roomNumbers) {
                Room room = new Room();
                room.setRoomNumber(floor + num);
                room.setFloor(floor);
                room.setRoomTypeId(typeIds[typeIndex % 3]);
                room.setDescription("位于" + floor + "楼的房间");
                roomService.create(room);
                typeIndex++;
            }
        }

        User user1 = new User();
        user1.setName("张三");
        user1.setPhone("13800138001");
        user1.setIdCard("110101199001011234");
        user1.setMemberLevel(MemberLevel.GOLD);
        userService.create(user1);

        User user2 = new User();
        user2.setName("李四");
        user2.setPhone("13800138002");
        user2.setIdCard("110101199002025678");
        user2.setMemberLevel(MemberLevel.NORMAL);
        userService.create(user2);
    }
}
