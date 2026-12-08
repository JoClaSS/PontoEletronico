package com.empresa.mvcpontoeletronico.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * Valida a arquitetura MVC: controller -> service -> repository -> entity,
 * sem pular camadas nem dependencias reversas.
 */
class ArchitectureRulesTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.empresa.mvcpontoeletronico");
    }

    @Test
    void mvcLayersRespectDependencyDirection() {
        ArchRule rule = layeredArchitecture()
                .consideringAllDependencies()
                .layer("Controllers").definedBy("..controllers..")
                .layer("Services").definedBy("..services..")
                .layer("Repositories").definedBy("..repositories..")
                .layer("Model").definedBy("..entities..", "..dto..", "..dtos..")
                .layer("Security").definedBy("..security..")
                .layer("Config").definedBy("..config..")

                .whereLayer("Controllers").mayNotBeAccessedByAnyLayer()
                .whereLayer("Repositories").mayOnlyBeAccessedByLayers("Services", "Config")
                .whereLayer("Services").mayOnlyBeAccessedByLayers("Controllers", "Config", "Security");

        rule.check(classes);
    }

    @Test
    void entitiesMustNotDependOnUpperLayers() {
        ArchRule rule = noClasses().that().resideInAPackage("..entities..")
                .should().dependOnClassesThat(
                        resideInAPackage("..controllers..")
                                .or(resideInAPackage("..services.."))
                                .or(resideInAPackage("..repositories.."))
                );

        rule.check(classes);
    }
}
