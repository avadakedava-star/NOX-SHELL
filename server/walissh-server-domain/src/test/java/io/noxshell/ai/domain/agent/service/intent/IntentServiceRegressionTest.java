package io.noxshell.ai.domain.agent.service.intent;

import io.noxshell.ai.domain.agent.model.valobj.intent.IntentTypeEnumVO;
import io.noxshell.ai.domain.agent.service.intent.classifier.impl.LLMIntentClassifier;
import io.noxshell.ai.domain.agent.service.intent.classifier.impl.RuleIntentClassifier;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@RunWith(MockitoJUnitRunner.class)
public class IntentServiceRegressionTest {
    @Spy private RuleIntentClassifier rules = new RuleIntentClassifier();
    @Spy private ContextTracker tracker = new ContextTracker();
    @Mock private LLMIntentClassifier llm;
    @InjectMocks private IntentService service;

    @Test
    public void matchesAcrossLinesAndIgnoresCaseWithoutCallingLlm() {
        for (String message : new String[]{
                "nginx 502 报错\nconnect() failed",
                "nginx 502 OOM", "nginx 502 oom", "nginx 502 OoM",
                "排查 nginx 502 报错\r\n问题"}) {
            var result = service.classify(message, "user", message);
            assertEquals(message, IntentTypeEnumVO.DIAGNOSE, result.getIntent());
            assertEquals(message, 0.8, result.getConfidence(), 0.0001);
        }
        var monitor = service.classify("monitor", "user", "CHECK NGINX\n状态和使用率");
        assertEquals(IntentTypeEnumVO.MONITOR, monitor.getIntent());
        assertEquals(0.8, monitor.getConfidence(), 0.0001);
        assertEquals("nginx", monitor.getEntities().get("service"));
        verifyNoInteractions(llm);
    }

    @Test
    public void cacheHitRestoresTheCurrentIntentAfterAnInterveningTurn() {
        var first = service.classify("s", "user", "nginx 502 报错");
        var second = service.classify("s", "user", "查看 nginx 状态");
        assertEquals(IntentTypeEnumVO.MONITOR, second.getIntent());
        assertSame(second, service.getLastIntentResult("s"));

        var repeated = service.classify("s", "user", "nginx 502 报错");
        assertSame(first, repeated);
        assertSame(repeated, service.getLastIntentResult("s"));
        assertEquals(IntentTypeEnumVO.DIAGNOSE, repeated.getIntent());
        verify(rules, times(2)).classify(anyString(), any());
        verifyNoInteractions(llm);
    }

    @Test
    public void distinctMessagesWithEqualHashCodesDoNotShareAnIntent() {
        String first = "nginx 502 报错 Aa";
        String second = "nginx 502 报错 BB";
        assertEquals(first.hashCode(), second.hashCode());
        service.classify("s", "user", first);
        service.classify("s", "user", second);
        verify(rules, times(2)).classify(anyString(), any());
    }
}
