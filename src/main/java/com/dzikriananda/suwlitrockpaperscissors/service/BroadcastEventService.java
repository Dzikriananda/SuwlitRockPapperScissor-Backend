package com.dzikriananda.suwlitrockpaperscissors.service;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;


@Component
public class BroadcastEventService {

    private final Sinks.Many<String> disconnectedUserSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<String> finishedRoomSink = Sinks.many().multicast().onBackpressureBuffer();


    public Flux<String> getDisconnectedSessionIdListener() {
        return disconnectedUserSink.asFlux();
    }
    public Flux<String> getFinishedRoomListener() {
        return finishedRoomSink.asFlux();
    }


    public void broadcastDisconnectedUser(String message) {
        disconnectedUserSink.tryEmitNext(message);
    }
    public void broadcastFinishedRoom(String message) {
        finishedRoomSink.tryEmitNext(message);
    }



}
