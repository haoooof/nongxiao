package com.nongxiao.controller;

import com.nongxiao.common.BusinessException;
import com.nongxiao.common.Result;
import com.nongxiao.dto.LoginRequest;
import com.nongxiao.dto.RegisterRequest;
import com.nongxiao.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 用户控制器
 */
@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }

    @ApiOperation("发送验证码")
    @PostMapping("/sendCode")
    public Result<?> sendCode(@RequestParam String phone) {
        userService.sendVerifyCode(phone);
        return Result.success("验证码已发送");
    }

    @ApiOperation("退出登录")
    @PostMapping("/logout")
    public Result<?> logout(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userService.logout(userId);
        return Result.success();
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/current")
    public Result<?> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getCurrentUser(userId));
    }

    @ApiOperation("申请成为专家")
    @PutMapping("/applyExpert")
    public Result<?> applyExpert(HttpServletRequest request,
                                  @RequestParam String expertise,
                                  @RequestParam String introduction) {
        Long userId = (Long) request.getAttribute("userId");
        userService.applyExpert(userId, expertise, introduction);
        return Result.success("申请已提交，等待审核");
    }

    @ApiOperation("管理员审核专家")
    @PutMapping("/auditExpert")
    public Result<?> auditExpert(HttpServletRequest request,
                                  @RequestParam Long userId,
                                  @RequestParam Integer status) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            throw new BusinessException(403, "无权限");
        }
        userService.auditExpert(userId, status);
        return Result.success();
    }
}
