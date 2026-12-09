package com.gdar463.tomcat;

import jakarta.servlet.ServletException;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.apache.catalina.valves.ValveBase;

import java.io.IOException;
import java.io.Writer;

public class ErrorValve extends ValveBase {
    public ErrorValve() {
        super(true);
    }

    @Override
    public void invoke(Request request, Response response) throws IOException, ServletException {
        getNext().invoke(request, response);

        if (request.isAsync() && !request.isAsyncCompleting()) {
            return;
        }

        response.setSuspended(false);

        if (response.getContentWritten() > 0 || !response.setErrorReported()) {
            return;
        }

        try {
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            Writer writer = response.getReporter();
            if (writer != null) {
                writer.write(response.getMessage());
                response.finishResponse();
            }
        } catch (IOException |
                 IllegalStateException ignored) {
        }
    }
}
