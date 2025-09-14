package com.dzikriananda.suwlitrockpaperscissors.service;

import com.dzikriananda.suwlitrockpaperscissors.model.game.GameResult;
import com.dzikriananda.suwlitrockpaperscissors.model.game.GameStatus;
import com.dzikriananda.suwlitrockpaperscissors.model.game.GameStatusWrapperForBroadcast;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;


@Component
public class BroadcastEventService {

    private final Sinks.Many<String> disconnectedUserSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<String> finishedRoomSink = Sinks.many().multicast().onBackpressureBuffer();

    private final Sinks.Many<String> gameResultRoomIdSink = Sinks.many().multicast().onBackpressureBuffer();

    private final Sinks.Many<GameStatusWrapperForBroadcast> gamePlayResultSinks = Sinks.many().multicast().onBackpressureBuffer();


    public Flux<String> getGameResultRoomIdListener() { return gameResultRoomIdSink.asFlux();}
    public Flux<GameStatusWrapperForBroadcast> getGamePlayResultListener () { return gamePlayResultSinks.asFlux();}

    public Flux<String> getDisconnectedSessionIdListener() {
        return disconnectedUserSink.asFlux();
    }
    public Flux<String> getFinishedRoomListener() {
        return finishedRoomSink.asFlux();
    }


    public void broadcastDisconnectedUser(String message) {
        System.out.println("try to emit disconnected user message: " + message);
        Sinks.EmitResult result = disconnectedUserSink.tryEmitNext(message);
        if (result.isFailure()) {
            System.out.println("Failed to emit disconnected user message: " + result);
        }
    }
    public void broadcastFinishedRoom(String message) {
        System.out.println("try to emit finished room message: " + message);
        Sinks.EmitResult result = finishedRoomSink.tryEmitNext(message);
        if (result.isFailure()) {
            System.out.println("Failed to emit finished room  message: " + result);
        }
    }

    public void broadcastGameResultRoomId(String message) {
        System.out.println("try to emit broadcastGameResultRoomId play at room : " + message);
        Sinks.EmitResult result = gameResultRoomIdSink.tryEmitNext(message);
        if (result.isFailure()) {
            System.out.println("Failed to emit  broadcastGameResultRoomId  message: " + result);
        }
    }

    public void broadcastGamePlayResult(GameStatusWrapperForBroadcast message) {
        System.out.println("try to emit broadcastGamePlayResult play at room : " + message);
        Sinks.EmitResult result = gamePlayResultSinks.tryEmitNext(message);
        if (result.isFailure()) {
            System.out.println("Failed to emit broadcastGameResultRoomIdToController  message: " + result);
        }
    }



}
