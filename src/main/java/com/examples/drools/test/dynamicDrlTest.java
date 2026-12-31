package com.examples.drools.test;

import java.nio.charset.StandardCharsets;

import org.drools.compiler.kie.builder.impl.InternalKieModule;
import org.kie.api.KieServices;
import org.kie.api.builder.KieRepository;
import org.kie.api.builder.ReleaseId;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.internal.io.ResourceFactory;

import com.examples.drools.fact.Message;
import com.examples.drools.utils.DroolsUtils;
import com.examples.drools.utils.ResourceWrapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class dynamicDrlTest {

    private static final String RULESFILE_NAME = "rules.drl";

    private static final String rules =
            "package com.examples.drools.test; import com.examples.drools.fact.Message; "
                    + "rule \"Hello World \" when message:Message (status == \"0\") "
                    + "then System.out.println(\"hello, Drools!\"); end";

    public static void main(String[] args) {
        KieServices kieServices = KieServices.Factory.get();
        ReleaseId releaseId = kieServices.newReleaseId("com", "examples", "1.0.0");

        InternalKieModule kJar = DroolsUtils.initKieJar(kieServices, releaseId);
        KieRepository repository = kieServices.getRepository();
        repository.addKieModule(kJar);
        KieContainer kieContainer = kieServices.newKieContainer(releaseId);

        Message message = new Message();
        message.setStatus("0");
        fireRules(kieContainer, message);
        log.info("-----first fire end-------");

        kJar = DroolsUtils.createKieJar(kieServices, releaseId,
                new ResourceWrapper(ResourceFactory.newByteArrayResource(rules.getBytes(StandardCharsets.UTF_8)),
                        RULESFILE_NAME));
        repository.addKieModule(kJar);
        kieContainer.updateToVersion(releaseId);

        fireRules(kieContainer, message);
        log.info("-----second fire end-------");
    }

    private static void fireRules(KieContainer kieContainer, Message message) {
        try (KieSession session = kieContainer.newKieSession()) {
            session.insert(message);
            session.fireAllRules();
        } catch (Exception e) {
            log.error("Failed to fire rules", e);
        }
    }
}
