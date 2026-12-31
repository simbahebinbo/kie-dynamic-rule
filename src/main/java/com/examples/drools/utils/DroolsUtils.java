package com.examples.drools.utils;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.drools.compiler.kie.builder.impl.InternalKieModule;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.builder.ReleaseId;
import org.kie.api.builder.Results;
import org.kie.api.builder.model.KieBaseModel;
import org.kie.api.builder.model.KieModuleModel;
import org.kie.api.builder.model.KieSessionModel;
import org.kie.api.conf.EqualityBehaviorOption;
import org.kie.api.conf.EventProcessingOption;
import org.kie.internal.io.ResourceFactory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DroolsUtils {

    private static final String RULES_PATH = "rules";

    private static List<File> getRuleFiles() {
        List<File> list = new ArrayList<>();
        URL url = Thread.currentThread().getContextClassLoader().getResource(RULES_PATH);
        if (url == null) {
            return list;
        }
        File[] files = new File(url.getPath()).listFiles((dir, name) -> name.endsWith(".drl"));
        if (files != null) {
            Collections.addAll(list, files);
        }
        return list;
    }

    public static InternalKieModule initKieJar(@NonNull KieServices ks, @NonNull ReleaseId releaseId) {
        KieFileSystem kfs = createKieFileSystemWithKProject(ks, true);
        kfs.writePomXML(getPom(releaseId));
        for (File file : getRuleFiles()) {
            kfs.write("src/main/resources/" + file.getName(),
                    ResourceFactory.newClassPathResource(RULES_PATH + File.separator + file.getName(), "UTF-8"));
        }
        KieBuilder kieBuilder = ks.newKieBuilder(kfs).buildAll();
        checkResults(kieBuilder);
        return (InternalKieModule) kieBuilder.getKieModule();
    }

    public static InternalKieModule createKieJar(@NonNull KieServices ks, @NonNull ReleaseId releaseId,
                                                 @NonNull ResourceWrapper resourceWrapper) {
        KieFileSystem kfs = createKieFileSystemWithKProject(ks, true);
        kfs.writePomXML(getPom(releaseId));
        kfs.write("src/main/resources/" + resourceWrapper.getTargetResourceName(), resourceWrapper.getResource());
        KieBuilder kieBuilder = ks.newKieBuilder(kfs).buildAll();
        checkResults(kieBuilder);
        return (InternalKieModule) kieBuilder.getKieModule();
    }

    private static void checkResults(@NonNull KieBuilder kieBuilder) {
        Results results = kieBuilder.getResults();
        results.getMessages().forEach(message -> log.info("{}: {}", message.getLevel(), message.getText()));
        if (results.hasMessages(Message.Level.ERROR)) {
            throw new IllegalStateException("Error creating KieBuilder.");
        }
    }

    public static KieFileSystem createKieFileSystemWithKProject(@NonNull KieServices ks, boolean isDefault) {
        KieModuleModel kproj = ks.newKieModuleModel();
        KieBaseModel kieBaseModel = kproj.newKieBaseModel("KBase").setDefault(isDefault)
                .setEqualsBehavior(EqualityBehaviorOption.EQUALITY)
                .setEventProcessingMode(EventProcessingOption.STREAM);
        kieBaseModel.newKieSessionModel("KSession").setDefault(isDefault)
                .setType(KieSessionModel.KieSessionType.STATEFUL);
        KieFileSystem kfs = ks.newKieFileSystem();
        kfs.writeKModuleXML(kproj.toXML());
        return kfs;
    }

    public static String getPom(@NonNull ReleaseId releaseId, ReleaseId... dependencies) {
        StringBuilder pom = new StringBuilder();
        pom.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
                .append("<project xmlns=\"http://maven.apache.org/POM/4.0.0\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n")
                .append("         xsi:schemaLocation=\"http://maven.apache.org/POM/4.0.0 http://maven.apache.org/maven-v4_0_0.xsd\">\n")
                .append("  <modelVersion>4.0.0</modelVersion>\n\n")
                .append("  <groupId>").append(releaseId.getGroupId()).append("</groupId>\n")
                .append("  <artifactId>").append(releaseId.getArtifactId()).append("</artifactId>\n")
                .append("  <version>").append(releaseId.getVersion()).append("</version>\n\n");
        if (dependencies != null && dependencies.length > 0) {
            pom.append("<dependencies>\n");
            for (ReleaseId dep : dependencies) {
                pom.append("  <dependency>\n")
                        .append("    <groupId>").append(dep.getGroupId()).append("</groupId>\n")
                        .append("    <artifactId>").append(dep.getArtifactId()).append("</artifactId>\n")
                        .append("    <version>").append(dep.getVersion()).append("</version>\n")
                        .append("  </dependency>\n");
            }
            pom.append("</dependencies>\n");
        }
        return pom.append("</project>").toString();
    }
}
