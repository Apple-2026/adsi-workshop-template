package com.example.attendance.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "com.example.attendance", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule controllers_should_only_depend_on_services =
            classes().that().haveSimpleNameEndingWith("Controller")
                    .should().onlyDependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.attendance..",
                            "org.springframework..",
                            "jakarta..",
                            "java..",
                            "com.fasterxml.."
                    );

    @ArchTest
    static final ArchRule services_should_not_depend_on_controllers =
            noClasses().that().haveSimpleNameEndingWith("ServiceImpl")
                    .should().dependOnClassesThat()
                    .haveSimpleNameEndingWith("Controller");

    @ArchTest
    static final ArchRule entities_should_not_depend_on_services =
            noClasses().that().areAnnotatedWith(jakarta.persistence.Entity.class)
                    .should().dependOnClassesThat()
                    .haveSimpleNameEndingWith("Service")
                    .orShould().dependOnClassesThat()
                    .haveSimpleNameEndingWith("Controller");
}
