package services.rules

import domain.models.Action
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RuleConfig {
    @Bean
    fun readRule(): ActionRule = ResourceLimitRule(Action.READ)

    @Bean
    fun writeRule(): ActionRule = ResourceLimitRule(Action.WRITE)

    @Bean
    fun executeRule(): ActionRule = ResourceLimitRule(Action.EXECUTE)
}