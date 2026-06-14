package com.hospital.hms.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
@Tag(name = "test", description = "测试控制层")
@Slf4j
public class TestController {


    @GetMapping("/string/{key}")
    @Operation(summary = "测试接口")
    public void StringTest(@PathVariable String key){
        System.out.println(key);
    }
}
