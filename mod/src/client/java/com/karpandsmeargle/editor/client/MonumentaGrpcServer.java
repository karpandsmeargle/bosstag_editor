package com.karpandsmeargle.editor.client;

import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.TimeUnit;

public final class MonumentaGrpcServer implements AutoCloseable {
    public static final int DEFAULT_PORT = 50051;

    private final Server server;

    public MonumentaGrpcServer(MonumentaFetcher fetcher, int port) {
        server = NettyServerBuilder
            .forAddress(new InetSocketAddress("127.0.0.1", port))
            .build();
    }

    public void start() throws IOException {
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown, "bosstag-editor-grpc-shutdown"));
        Main.LOGGER.info("Started Monumenta gRPC server on localhost:{}", server.getPort());
    }

    @Override
    public void close() {
        shutdown();
    }

    private void shutdown() {
        server.shutdown();
        try {
            if (!server.awaitTermination(5, TimeUnit.SECONDS)) {
                server.shutdownNow();
            }
        } catch (InterruptedException e) {
            server.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
