package co.edu.unicauca.servidorchat.capaConfiguracionWebSocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

  @Override
  public void configureMessageBroker(MessageBrokerRegistry config) {   
    // Configurar brokers para chat, reacciones y canciones
    config.enableSimpleBroker("/chatGrupal", "/chatPrivado", "/brokerDeReacciones", "/brokerDeCanciones"); 
    config.setApplicationDestinationPrefixes("/apiChat", "/app");
    config.setUserDestinationPrefix("/apiChatPrivado");
  }

  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
      registry.addEndpoint("/ws")
            .setAllowedOriginPatterns("*")
            .withSockJS();
  }
}
