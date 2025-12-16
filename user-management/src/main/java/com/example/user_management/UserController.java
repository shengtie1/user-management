package com.example.user_management;
import org.springframework.web.bind.annotation.*; // 核心Web注解
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
@RestController
@RequestMapping("/user")
public class UserController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // 构造函数注入依赖
    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 注册接口（密码加密）
    @PostMapping("/register")
    public Map<String, Object> register(@Valid @RequestBody RegisterDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // 密码加密
        User saveUser = userRepository.save(user);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "注册成功");
        result.put("data", saveUser);
        return result;
    }

    // 登录接口（密码校验）
    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody RegisterDTO dto) {
        Optional<User> userOptional = userRepository.findByUsername(dto.getUsername());
        if (userOptional.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 500);
            error.put("message", "用户不存在");
            return error;
        }

        User user = userOptional.get();
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 500);
            error.put("message", "密码错误");
            return error;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "登录成功");
        result.put("data", user);
        return result;
    }

    // 分页查询接口
    @GetMapping("/page")
    public Map<String, Object> getUsers(@RequestParam int page, @RequestParam int size) {
        Page<User> userPage = userRepository.findAll(PageRequest.of(page, size));

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "查询成功");
        result.put("total", userPage.getTotalElements());
        result.put("data", userPage.getContent());
        return result;
    }

    // 修改接口
    @PutMapping
    public Map<String, Object> updateUser(@RequestBody User user) {
        User updateUser = userRepository.save(user);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "修改成功");
        result.put("data", updateUser);
        return result;
    }

    // 删除接口（返回JSON格式）
    @DeleteMapping("/{id}")
    public Map<String, String> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        Map<String, String> result = new HashMap<>();
        result.put("code", "200");
        result.put("message", "用户删除成功");
        return result;
    }
}