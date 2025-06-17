package com.dzikriananda.multimatic_backend.service;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;


@Component
public class BroadcastEventService {

    private final Sinks.Many<String> sink = Sinks.many().multicast().onBackpressureBuffer();

    public Flux<String> getDisconnectedSessionIdListener() {
        return sink.asFlux();
    }

    public void broadcast(String message) {
        sink.tryEmitNext(message);
    }


}
