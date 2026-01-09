/*
 * Copyright 2021 the original author or authors.
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * https://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.yourorg;

import org.junit.jupiter.api.Test;
import org.openrewrite.DocumentExample;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

/**
 * StringBufferToStringBuilder recipe 的测试类
 * 演示如何将 StringBuffer 替换为 StringBuilder
 */
class StringBufferToStringBuilderTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new StringBufferToStringBuilder())
            .parser(JavaParser.fromJavaVersion()
                .logCompilationWarningsAndErrors(true));
    }

    @DocumentExample
    @Test
    void replaceStringBufferWithStringBuilder() {
        rewriteRun(
            // language=java
            java(
                """
                class Test {
                    void method() {
                        StringBuffer sb = new StringBuffer();
                        sb.append("Hello");
                        sb.append(" World");
                        String result = sb.toString();
                    }
                }
                """,
                """
                class Test {
                    void method() {
                        StringBuilder sb = new StringBuilder();
                        sb.append("Hello");
                        sb.append(" World");
                        String result = sb.toString();
                    }
                }
                """
            )
        );
    }

    @Test
    void replaceStringBufferWithInitialCapacity() {
        rewriteRun(
            // language=java
            java(
                """
                class Test {
                    void method() {
                        StringBuffer sb = new StringBuffer(100);
                        sb.append("Hello");
                    }
                }
                """,
                """
                class Test {
                    void method() {
                        StringBuilder sb = new StringBuilder(100);
                        sb.append("Hello");
                    }
                }
                """
            )
        );
    }

    @Test
    void replaceStringBufferWithString() {
        rewriteRun(
            // language=java
            java(
                """
                class Test {
                    void method() {
                        StringBuffer sb = new StringBuffer("Initial text");
                        sb.append(" more text");
                    }
                }
                """,
                """
                class Test {
                    void method() {
                        StringBuilder sb = new StringBuilder("Initial text");
                        sb.append(" more text");
                    }
                }
                """
            )
        );
    }

    @Test
    void replaceStringBufferAsField() {
        rewriteRun(
            // language=java
            java(
                """
                class Test {
                    private StringBuffer buffer = new StringBuffer();

                    void append(String text) {
                        buffer.append(text);
                    }
                }
                """,
                """
                class Test {
                    private StringBuilder buffer = new StringBuilder();

                    void append(String text) {
                        buffer.append(text);
                    }
                }
                """
            )
        );
    }

    @Test
    void replaceStringBufferAsReturnType() {
        rewriteRun(
            // language=java
            java(
                """
                class Test {
                    StringBuffer getBuffer() {
                        return new StringBuffer("test");
                    }
                }
                """,
                """
                class Test {
                    StringBuilder getBuffer() {
                        return new StringBuilder("test");
                    }
                }
                """
            )
        );
    }

    @Test
    void replaceStringBufferAsParameter() {
        rewriteRun(
            // language=java
            java(
                """
                class Test {
                    void process(StringBuffer buffer) {
                        buffer.append("text");
                    }

                    void caller() {
                        process(new StringBuffer());
                    }
                }
                """,
                """
                class Test {
                    void process(StringBuilder buffer) {
                        buffer.append("text");
                    }

                    void caller() {
                        process(new StringBuilder());
                    }
                }
                """
            )
        );
    }

    @Test
    void noChangeWhenAlreadyUsingStringBuilder() {
        rewriteRun(
            // language=java
            java(
                """
                class Test {
                    void method() {
                        StringBuilder sb = new StringBuilder();
                        sb.append("Hello World");
                    }
                }
                """
            )
        );
    }
}
