package com.hotel.service;

import com.hotel.model.MemberLevel;
import com.hotel.model.User;
import com.hotel.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private DataStorage dataStorage;

    public User create(User user) {
        user.setId(dataStorage.userIdGenerator.getAndIncrement());
        if (user.getMemberLevel() == null) {
            user.setMemberLevel(MemberLevel.NORMAL);
        }
        dataStorage.users.put(user.getId(), user);
        return user;
    }

    public User getById(Long id) {
        return dataStorage.users.get(id);
    }

    public List<User> getAll() {
        return dataStorage.users.values().stream().collect(Collectors.toList());
    }

    public User update(Long id, User user) {
        User existing = dataStorage.users.get(id);
        if (existing != null) {
            user.setId(id);
            dataStorage.users.put(id, user);
            return user;
        }
        return null;
    }

    public boolean delete(Long id) {
        return dataStorage.users.remove(id) != null;
    }
}
