package com.empresa.mvcpontoeletronico.architecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaPackage;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.library.metrics.ArchitectureMetrics;
import com.tngtech.archunit.library.metrics.ComponentDependencyMetrics;
import com.tngtech.archunit.library.metrics.MetricsComponents;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Substitui o relatorio do jdepend (Ca, Ce, A, I, D) por pacote.
 */
class PackageMetricsTest {

    @Test
    void printComponentDependencyMetricsPerPackage() {
        JavaClasses classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.empresa.mvcpontoeletronico");

        JavaPackage root = classes.getPackage("com.empresa.mvcpontoeletronico");
        Set<JavaPackage> packages = new HashSet<>(root.getSubpackagesInTree());
        packages.add(root);

        MetricsComponents<JavaClass> components = MetricsComponents.fromPackages(packages);
        ComponentDependencyMetrics metrics = ArchitectureMetrics.componentDependencyMetrics(components);

        List<String> identifiers = new ArrayList<>();
        components.forEach(component -> identifiers.add(component.getIdentifier()));
        Collections.sort(identifiers);

        System.out.printf("%-60s %5s %5s %6s %6s %6s%n", "Pacote", "Ca", "Ce", "A", "I", "D");
        for (String id : identifiers) {
            System.out.printf("%-60s %5d %5d %6.2f %6.2f %6.2f%n",
                    id,
                    metrics.getAfferentCoupling(id),
                    metrics.getEfferentCoupling(id),
                    metrics.getAbstractness(id),
                    metrics.getInstability(id),
                    metrics.getNormalizedDistanceFromMainSequence(id));
        }
    }
}
