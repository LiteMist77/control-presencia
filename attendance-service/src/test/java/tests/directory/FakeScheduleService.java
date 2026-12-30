package tests.directory;

import io.javalin.Javalin;
import io.javalin.http.Context;

public final class FakeScheduleService {
    private final Javalin server;
    private final String address;
    private int status = 200;
    private String body = "";
    private String lastRequest = "";

    public FakeScheduleService() {
        server = Javalin.create(config -> {
            config.startup.showJavalinBanner = false;
            config.routes.get("/*", this::answerTo);
        }).start(0);
        address = "http://localhost:" + server.port();
    }

    public String address() {
        return address;
    }

    public void answer(int status, String body) {
        this.status = status;
        this.body = body.replace('\'', '"');
    }

    public String lastRequest() {
        return lastRequest;
    }

    public void stop() {
        server.stop();
    }

    private void answerTo(Context context) {
        lastRequest = context.req().getRequestURI() + "?" + context.queryString();
        context.status(status).result(body);
    }
}
