/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform;

import org.junit.Test;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.dialect.IDialect;
import org.thymeleaf.standard.StandardDialect;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.FileTemplateResolver;

/**
 * class for ymltemplateresolvetest functionality
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class YmlTemplateResolveTest {

    @Test
    public void testForeach() {
        TemplateEngine templateEngine = new TemplateEngine();

        FileTemplateResolver templateResolver = new FileTemplateResolver();
        templateResolver.setPrefix("D:\\github\\mydp\\mydp-app\\ozone\\");
        templateResolver.setSuffix(".yaml");

        templateResolver.setTemplateMode(TemplateMode.TEXT);
        templateEngine.setTemplateResolver(templateResolver);
        IDialect dialect = new StandardDialect();
        templateEngine.setDialect(dialect);
        Context ctx = new Context();
        ctx.setVariable("title", "Thymeleaf Demo");
        ctx.setVariable("message", "Hello, Thymeleaf!");
        ctx.setVariable("pv1", "test1");


        // resolve template
        //String template = "D:\\github\\mydp\\mydp-app\\ozone\\ozone-datanode-pv.yaml";
        String template = "ozone-datanode-pv";
        String renderedTemplate = templateEngine.process(template, ctx);
        // output resolved template
        System.out.println(renderedTemplate);
    }
}
