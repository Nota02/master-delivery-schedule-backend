package com.eventwheel.master_delivery_schedule.service;

import com.eventwheel.master_delivery_schedule.repository.User;
import com.eventwheel.master_delivery_schedule.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User create(User user) {
        Optional<User> optionalUser = userRepository.findByEmail(user.getEmail());
        if (optionalUser.isPresent()) {
            throw new IllegalStateException("User with email " + user.getEmail() + " already exists");
        }
        return userRepository.save(user);
    }

    public void delete(Long id) {
        userRepository.findById(id).orElseThrow(() -> new IllegalStateException("User with id " + id + " does not exist"));
        userRepository.deleteById(id);
    }

    @Transactional //Для этих методов будет сделан роллбек при ошибке, атомарность, вызывать save не обязательно
    public void update(Long id, String email, String name) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            throw new IllegalStateException("User with id " + id + " does not exist");
        }
        User user = optionalUser.get();
        if (email != null && !email.equals(user.getEmail())) {
            Optional<User> foundByEmail = userRepository.findByEmail(email);
            if (foundByEmail.isPresent()) {
                throw new IllegalStateException("User with email " + email + " already exists");
            }
            user.setEmail(email);
        }

        if (name != null && !name.equals(user.getName())) {
            user.setName(name);
        }
    }


}
