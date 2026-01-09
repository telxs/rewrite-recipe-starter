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

import lombok.EqualsAndHashCode;
import lombok.Value;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Preconditions;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.search.UsesType;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeUtils;

/**
 * 将 StringBuffer 替换为 StringBuilder 以提升性能
 * 在单线程环境下，StringBuilder 比 StringBuffer 更快，因为它不需要同步
 */
@Value
@EqualsAndHashCode(callSuper = false)
public class StringBufferToStringBuilder extends Recipe {

    @Override
    public String getDisplayName() {
        return "Replace StringBuffer with StringBuilder";
    }

    @Override
    public String getDescription() {
        return "Replace `StringBuffer` with `StringBuilder` for better performance in single-threaded contexts. " +
               "`StringBuilder` is faster because it doesn't have the synchronization overhead of `StringBuffer`.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return Preconditions.check(
                new UsesType<>("java.lang.StringBuffer", false),
                new JavaIsoVisitor<ExecutionContext>() {
                    @Override
                    public J.NewClass visitNewClass(J.NewClass newClass, ExecutionContext ctx) {
                        J.NewClass nc = super.visitNewClass(newClass, ctx);

                        // 检查是否是 StringBuffer 的实例化
                        if (TypeUtils.isOfClassType(nc.getType(), "java.lang.StringBuffer")) {
                            // 替换类型引用
                            nc = nc.withClazz(
                                nc.getClazz().withType(
                                    nc.getClazz().getType()
                                        .withFullyQualifiedName("java.lang.StringBuilder")
                                )
                            );

                            // 更新实际类型
                            if (nc.getType() != null) {
                                nc = nc.withType(
                                    nc.getType().withFullyQualifiedName("java.lang.StringBuilder")
                                );
                            }
                        }

                        return nc;
                    }

                    @Override
                    public J.VariableDeclarations visitVariableDeclarations(J.VariableDeclarations multiVariable, ExecutionContext ctx) {
                        J.VariableDeclarations vd = super.visitVariableDeclarations(multiVariable, ctx);

                        // 检查变量声明类型
                        if (vd.getTypeExpression() != null &&
                            TypeUtils.isOfClassType(vd.getTypeExpression().getType(), "java.lang.StringBuffer")) {

                            vd = vd.withTypeExpression(
                                vd.getTypeExpression().withType(
                                    vd.getTypeExpression().getType()
                                        .withFullyQualifiedName("java.lang.StringBuilder")
                                )
                            );
                        }

                        return vd;
                    }

                    @Override
                    public J.MethodDeclaration visitMethodDeclaration(J.MethodDeclaration method, ExecutionContext ctx) {
                        J.MethodDeclaration md = super.visitMethodDeclaration(method, ctx);

                        // 检查返回类型
                        if (md.getReturnTypeExpression() != null &&
                            TypeUtils.isOfClassType(md.getReturnTypeExpression().getType(), "java.lang.StringBuffer")) {

                            md = md.withReturnTypeExpression(
                                md.getReturnTypeExpression().withType(
                                    md.getReturnTypeExpression().getType()
                                        .withFullyQualifiedName("java.lang.StringBuilder")
                                )
                            );
                        }

                        return md;
                    }
                }
        );
    }
}
