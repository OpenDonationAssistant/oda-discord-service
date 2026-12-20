package io.github.opendonationassistant.webhook.listener.handler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import io.github.opendonationassistant.events.webhook.WebhookChangedEvent;
import io.github.opendonationassistant.webhook.repository.Webhook;
import io.github.opendonationassistant.webhook.repository.WebhookDataRepository;
import io.micronaut.serde.ObjectMapper;
import java.io.IOException;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class WebhookChangedEventHandlerTest {

  private WebhookDataRepository repository;
  private WebhookChangedEventHandler handler;

  @BeforeEach
  public void setUp() {
    repository = mock(WebhookDataRepository.class);
    handler = new WebhookChangedEventHandler(
      mock(ObjectMapper.class),
      repository
    );
  }

  private static WebhookChangedEvent event(WebhookChangedEvent.Event event) {
    return event(WebhookChangedEvent.Type.DISCORD, event);
  }

  private static WebhookChangedEvent event(
    WebhookChangedEvent.Type type,
    WebhookChangedEvent.Event event
  ) {
    return new WebhookChangedEvent(
      "hook-1",
      "recipient-1",
      "https://example.com/hook",
      type,
      Map.of(),
      true,
      event
    );
  }

  @Test
  public void savesOnCreated() throws IOException {
    handler.handle(event(WebhookChangedEvent.Event.WEBHOOK_CREATED));

    verify(repository).save(
      new Webhook("hook-1", "recipient-1", "https://example.com/hook", true)
    );
  }

  @Test
  public void savesOnUpdated() throws IOException {
    handler.handle(event(WebhookChangedEvent.Event.WEBHOOK_UPDATED));

    verify(repository).save(
      new Webhook("hook-1", "recipient-1", "https://example.com/hook", true)
    );
  }

  @Test
  public void deletesOnDeleted() throws IOException {
    handler.handle(event(WebhookChangedEvent.Event.WEBHOOK_DELETED));

    verify(repository).deleteById("hook-1");
    verify(repository, never()).save(any());
  }

  @Test
  public void skipsNonDiscordWebhooks() throws IOException {
    handler.handle(
      event(
        WebhookChangedEvent.Type.TELEGRAM,
        WebhookChangedEvent.Event.WEBHOOK_CREATED
      )
    );

    verify(repository, never()).save(any());
    verify(repository, never()).deleteById(any());
  }
}
