package com.flowpay.config

import org.springframework.amqp.core.Queue
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitConfig {
    @Bean
    fun cartaoQueue() = Queue("queue.cartao", true)

    @Bean
    fun emprestimoQueue() = Queue("queue.emprestimo", true)

    @Bean
    fun outrosQueue() = Queue("queue.outros", true)
}
