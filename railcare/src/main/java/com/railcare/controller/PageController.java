package com.railcare.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 演示包内置的静态入口：/admin 与 /admin/ 直接指向打包进 jar 的后台首页。
 * 后台采用哈希路由（/admin/#/dashboard），因此不需要其他服务端回退。
 */
@Controller
public class PageController {

    @GetMapping({"/admin", "/admin/"})
    public String adminIndex() {
        return "forward:/admin/index.html";
    }
}
