package com.empresa.mvcpontoeletronico.architecture;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

class LayerMetricsTest {

    @Test
    void printLayerDependencyMetrics() {

        JavaClasses classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.empresa.mvcpontoeletronico");

        Map<String, Set<JavaClass>> layers = new LinkedHashMap<>();

        layers.put("Apresentacao",
                classes.stream()
                .filter(c -> c.getPackageName().endsWith(".controllers")
                    || c.getPackageName().endsWith(".dtos")
                    || c.getPackageName().endsWith(".dto"))
                        .collect(Collectors.toSet()));

        layers.put("Negocio",
                classes.stream()
                .filter(c -> c.getPackageName().endsWith(".services")
                    || c.getPackageName().endsWith(".entities")
                    || c.getPackageName().endsWith(".security"))
                        .collect(Collectors.toSet()));

        layers.put("Fonte de Dados",
                classes.stream()
                .filter(c -> c.getPackageName().endsWith(".repositories"))
                        .collect(Collectors.toSet()));

        layers.put("Transversais",
                classes.stream()
                .filter(c -> c.getPackageName().endsWith(".config")
                    || c.getPackageName().endsWith(".exception"))
                        .collect(Collectors.toSet()));

        System.out.printf(
                "%-20s %5s %5s %8s %8s %8s%n",
                "Camada", "Ca", "Ce", "A", "I", "D"
        );

        System.out.println(
                "----------------------------------------------------------"
        );

        for (Map.Entry<String, Set<JavaClass>> entry : layers.entrySet()) {

            String layerName = entry.getKey();
            Set<JavaClass> layerClasses = entry.getValue();

            int ca = calculateAfferentCoupling(
                    layerName,
                    layerClasses,
                    layers
            );

            int ce = calculateEfferentCoupling(
                    layerName,
                    layerClasses,
                    layers
            );

            double abstractness = calculateAbstractness(layerClasses);

            double instability = calculateInstability(ca, ce);

            double distance = calculateDistanceFromMainSequence(
                    abstractness,
                    instability
            );

            System.out.printf(
                    "%-20s %5d %5d %8.2f %8.2f %8.2f%n",
                    layerName,
                    ca,
                    ce,
                    abstractness,
                    instability,
                    distance
            );
        }
    }

    private int calculateAfferentCoupling(
            String targetLayer,
            Set<JavaClass> targetClasses,
            Map<String, Set<JavaClass>> layers) {

        int ca = 0;

        for (Map.Entry<String, Set<JavaClass>> entry : layers.entrySet()) {

            String sourceLayer = entry.getKey();

            if (sourceLayer.equals(targetLayer)) {
                continue;
            }

            if (dependsOn(entry.getValue(), targetClasses)) {
                ca++;
            }
        }

        return ca;
    }

    private int calculateEfferentCoupling(
            String sourceLayer,
            Set<JavaClass> sourceClasses,
            Map<String, Set<JavaClass>> layers) {

        int ce = 0;

        for (Map.Entry<String, Set<JavaClass>> entry : layers.entrySet()) {

            String targetLayer = entry.getKey();

            if (targetLayer.equals(sourceLayer)) {
                continue;
            }

            if (dependsOn(sourceClasses, entry.getValue())) {
                ce++;
            }
        }

        return ce;
    }

    private boolean dependsOn(
            Set<JavaClass> sourceClasses,
            Set<JavaClass> targetClasses) {

        for (JavaClass source : sourceClasses) {

            for (Dependency dependency : source.getDirectDependenciesFromSelf()) {

                if (targetClasses.contains(dependency.getTargetClass())) {
                    return true;
                }
            }
        }

        return false;
    }

    private double calculateAbstractness(Set<JavaClass> classes) {

        if (classes.isEmpty()) {
            return 0.0;
        }

        // abstratas = interfaces + classes concretas marcadas "abstract" (nao so interfaces)
        long abstractClasses = classes.stream()
                .filter(javaClass ->
                        javaClass.isInterface() || javaClass.getModifiers().contains(JavaModifier.ABSTRACT))
                .count();

        return (double) abstractClasses / classes.size();
    }

    private double calculateInstability(int ca, int ce) {

        if (ca + ce == 0) {
            return 0.0;
        }

        return (double) ce / (ca + ce);
    }

    private double calculateDistanceFromMainSequence(
            double abstractness,
            double instability) {

        return Math.abs(
                abstractness + instability - 1.0
        );
    }
}
