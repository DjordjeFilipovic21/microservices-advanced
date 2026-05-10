package odrzavanjemikroservis.client;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class FeignHeaderInterceptor implements RequestInterceptor {

    private final Tracer tracer;

    @Override
    public void apply(RequestTemplate template) {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            Stream.of("X-Username", "X-User-Roles", "X-Authenticated-User")
                    .forEach(h -> {
                        String v = request.getHeader(h);
                        if (v != null) template.header(h, v);
                    });
        }

        Span currentSpan = tracer.currentSpan();
        if (currentSpan != null) {
            template.header("X-B3-TraceId", currentSpan.context().traceId());
            template.header("X-B3-SpanId",  currentSpan.context().spanId());
            template.header("X-B3-Sampled", "1");
        }
    }
}