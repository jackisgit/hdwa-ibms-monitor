package com.redxun.monitor.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.awt.*;


/**
 * @author szj
 * @createTime 2023/9/8
 * @description
 */
@Component
@Slf4j
public class RegisterFontsRunner implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Font font = new Font("Calibri", 1, 11);
        char[]  chars = new char[1];
        chars[0] = '0';
        if (font.canDisplayUpTo(chars, 0, 1) != -1) {
        }
        log.info("字体预加载完成");
    }
}
