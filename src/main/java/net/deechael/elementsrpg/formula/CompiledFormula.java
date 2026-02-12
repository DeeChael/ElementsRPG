package net.deechael.elementsrpg.formula;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.deechael.elementsrpg.libs.exp4j.Expression;
import net.deechael.elementsrpg.libs.exp4j.ExpressionBuilder;

public record CompiledFormula(String source, Expression expression) {

    public static Codec<CompiledFormula> codec(String... variables) {
        return Codec.STRING.flatXmap(
                s -> {
                    try {
                        Expression expr = new ExpressionBuilder(s).variables(variables).build();
                        return DataResult.success(new CompiledFormula(s, expr));
                    } catch (Exception e) {
                        return DataResult.error(() -> "Failed to compile expression: " + e.getMessage());
                    }
                },
                formula -> DataResult.success(formula.source())
        );
    }

    public static CompiledFormula of(String source, String... variables) {
        return new CompiledFormula(source, new ExpressionBuilder(source).variables(variables).build());
    }

}
