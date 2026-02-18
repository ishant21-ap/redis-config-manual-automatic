package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

@SpringBootTest
class SpringDefaultCachingApplicationTests {

	@Autowired
	private RedisTemplate redisTemplate;

	@Test
	void testRedis(){
		redisTemplate.opsForValue().set("email","gmail@gmail.com");
		Object salary = redisTemplate.opsForValue().get("salary");
		int a = 1;

	}

}
