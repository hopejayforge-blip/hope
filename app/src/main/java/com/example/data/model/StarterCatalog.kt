package com.example.data.model

import com.example.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

val STARTER_CATALOG: List<MarketplaceListing> = listOf(
    MarketplaceListing(
        id = "starter-graphing-calc",
        sellerId = "vendy_verified_campus",
        sellerName = "Thabo M.",
        sellerIsVip = true,
        title = "FX-CG50 Color Graphing Calculator",
        description = "Barely used graphing calculator cleared for Grade 10–12 final exams. Includes protective slide cover and fresh AAA batteries.",
        category = "Calculators & Stationery",
        grade = "Grade 12",
        priceCents = 65000L,
        originalPriceCents = 95000L,
        vpPrice = 950L,
        condition = "Like New",
        localDrawableRes = R.drawable.market_scientific_calculator,
        isUrgentFlashDeal = true,
        status = "available",
        isStarterShowcase = true,
    ),
    MarketplaceListing(
        id = "starter-physics-bundle",
        sellerId = "vendy_verified_campus",
        sellerName = "Amara K.",
        sellerIsVip = true,
        title = "Physics & Calculus Core Study Set",
        description = "Complete hardcover Physics Principles & Calculus Methods bundle with worked formula tabs and zero torn pages.",
        category = "Textbooks",
        grade = "Grade 11",
        priceCents = 24000L,
        originalPriceCents = 38000L,
        vpPrice = 540L,
        condition = "Good",
        localDrawableRes = R.drawable.market_physics_textbook,
        isUrgentFlashDeal = true,
        status = "available",
        isStarterShowcase = true,
    ),
    MarketplaceListing(
        id = "starter-study-headphones",
        sellerId = "vendy_verified_campus",
        sellerName = "Liam R.",
        sellerIsVip = false,
        title = "Studio Focus ANC Study Headphones",
        description = "Quiet wireless over-ear headphones built for late-night past paper marathons. 32-hour battery life with USB-C fast charge.",
        category = "Electronics",
        grade = "All Grades",
        priceCents = 52000L,
        vpPrice = 780L,
        condition = "Like New",
        localDrawableRes = R.drawable.market_study_headphones,
        status = "available",
        isStarterShowcase = true,
    ),
    MarketplaceListing(
        id = "starter-geometry-drafting",
        sellerId = "vendy_verified_campus",
        sellerName = "Nadia P.",
        sellerIsVip = false,
        title = "Precision Metal Geometry & Drafting Kit",
        description = "Anodized aluminum ruler, precision lock compass, and 180-degree steel protractor inside a padded felt sleeve.",
        category = "Calculators & Stationery",
        grade = "Grade 9",
        priceCents = 18000L,
        vpPrice = 260L,
        condition = "New",
        localDrawableRes = R.drawable.market_geometry_kit,
        status = "available",
        isStarterShowcase = true,
    ),
    MarketplaceListing(
        id = "starter-grade10-chem-notes",
        sellerId = "vendy_verified_campus",
        sellerName = "Zoe T.",
        sellerIsVip = true,
        title = "Grade 10 Chemistry Stoichiometry Cheat Sheets",
        description = "28-page color-coded study pack covering mole ratios, balancing redox equations, and empirical formulas with 40 solved drills.",
        category = "Study Guides & Notes",
        grade = "Grade 10",
        priceCents = 9000L,
        vpPrice = 140L,
        condition = "Like New",
        status = "available",
        isStarterShowcase = true,
    ),
    MarketplaceListing(
        id = "starter-grade8-algebra-sprint",
        sellerId = "vendy_verified_campus",
        sellerName = "Devon S.",
        sellerIsVip = false,
        title = "Grade 8 Algebra Foundations 1-on-1 Session",
        description = "45-minute live peer tutoring session covering linear equations, exponents, and word-problem setup before term tests.",
        category = "Peer Tutoring",
        grade = "Grade 8",
        priceCents = 15000L,
        vpPrice = 220L,
        condition = "New",
        status = "available",
        isStarterShowcase = true,
    ),
)

val STARTER_REQUESTS: List<MarketplaceRequest> = listOf(
    MarketplaceRequest(
        id = "starter-req-acc-10",
        buyerId = "vendy_verified_campus",
        buyerName = "Kagiso L.",
        buyerIsVip = true,
        title = "Looking for Grade 10 Accounting Workbook",
        description = "Need the New Era Accounting Grade 10 Workbook (clean or lightly penciled) before Monday practicals.",
        category = "Textbooks",
        grade = "Grade 10",
        budgetCents = 18000L,
        status = "open",
        isStarterShowcase = true,
    ),
    MarketplaceRequest(
        id = "starter-req-blazer-11",
        buyerId = "vendy_verified_campus",
        buyerName = "Sihle N.",
        buyerIsVip = false,
        title = "Need Navy School Blazer (Size 34 / Medium)",
        description = "Looking for a clean second-hand navy blazer in Good or Like New condition for Term 2 assembly.",
        category = "Uniforms",
        grade = "Grade 11",
        budgetCents = 35000L,
        status = "open",
        isStarterShowcase = true,
    ),
)

data class FormulaEntry(
    val id: String,
    val subject: String,
    val topic: String,
    val name: String,
    val formula: String,
    val notes: String,
)

val FORMULA_SHEET: List<FormulaEntry> = listOf(
    FormulaEntry(
        id = "quad",
        subject = "Mathematics",
        topic = "Algebra",
        name = "Quadratic Formula",
        formula = "x = (-b ± √(b² - 4ac)) / (2a)",
        notes = "For ax² + bx + c = 0 where a ≠ 0",
    ),
    FormulaEntry(
        id = "compound",
        subject = "Mathematics",
        topic = "Finance",
        name = "Compound Growth & Decay",
        formula = "A = P(1 + i)ⁿ   |   A = P(1 - i)ⁿ",
        notes = "P = principal, i = rate per period, n = periods",
    ),
    FormulaEntry(
        id = "arith",
        subject = "Mathematics",
        topic = "Sequences & Series",
        name = "Arithmetic Term & Sum",
        formula = "Tₙ = a + (n - 1)d   |   Sₙ = (n/2)[2a + (n - 1)d]",
        notes = "a = first term, d = common difference",
    ),
    FormulaEntry(
        id = "geom",
        subject = "Mathematics",
        topic = "Sequences & Series",
        name = "Geometric Term & Sum",
        formula = "Tₙ = arⁿ⁻¹   |   Sₙ = a(rⁿ - 1) / (r - 1)   |   S∞ = a / (1 - r)",
        notes = "S∞ converges when -1 < r < 1",
    ),
    FormulaEntry(
        id = "analytic",
        subject = "Mathematics",
        topic = "Analytical Geometry",
        name = "Distance, Midpoint & Gradient",
        formula = "d = √((x₂ - x₁)² + (y₂ - y₁)²)   |   m = (y₂ - y₁) / (x₂ - x₁)",
        notes = "Circle: (x - a)² + (y - b)² = r²",
    ),
    FormulaEntry(
        id = "trig",
        subject = "Mathematics",
        topic = "Trigonometry",
        name = "Identities & Triangle Rules",
        formula = "sin²θ + cos²θ = 1   |   a/sin A = b/sin B = c/sin C",
        notes = "Cosine rule: a² = b² + c² - 2bc cos A   |   Area = ½ab sin C",
    ),
    FormulaEntry(
        id = "calculus",
        subject = "Mathematics",
        topic = "Calculus",
        name = "First Principles & Power Rule",
        formula = "f'(x) = lim(h→0) [f(x + h) - f(x)] / h   |   d/dx (axⁿ) = anxⁿ⁻¹",
        notes = "Stationary points occur where f'(x) = 0",
    ),
    FormulaEntry(
        id = "prob",
        subject = "Mathematics",
        topic = "Probability",
        name = "Union & Mutually Exclusive",
        formula = "P(A ∪ B) = P(A) + P(B) - P(A ∩ B)",
        notes = "Independent: P(A ∩ B) = P(A) × P(B)",
    ),
    FormulaEntry(
        id = "kinematics",
        subject = "Physical Sciences",
        topic = "Mechanics",
        name = "Equations of Motion",
        formula = "v_f = v_i + aΔt   |   Δx = v_iΔt + ½aΔt²   |   v_f² = v_i² + 2aΔx",
        notes = "Constant acceleration; g = 9.8 m·s⁻² downward",
    ),
    FormulaEntry(
        id = "newton",
        subject = "Physical Sciences",
        topic = "Forces & Gravitation",
        name = "Newton's Laws & Gravitation",
        formula = "F_net = ma   |   f_k = μ_k N   |   F = Gm₁m₂ / r²",
        notes = "G = 6.67 × 10⁻¹¹ N·m²·kg⁻²",
    ),
    FormulaEntry(
        id = "momentum",
        subject = "Physical Sciences",
        topic = "Momentum & Impulse",
        name = "Linear Momentum & Impulse",
        formula = "p = mv   |   F_net Δt = Δp = m(v_f - v_i)",
        notes = "Total linear momentum conserved in isolated systems",
    ),
    FormulaEntry(
        id = "energy",
        subject = "Physical Sciences",
        topic = "Work, Energy & Power",
        name = "Work, Mechanical Energy & Power",
        formula = "W = FΔx cosθ   |   E_k = ½mv²   |   E_p = mgh   |   P = W / Δt",
        notes = "W_net = ΔE_k   |   P_ave = Fv_ave",
    ),
    FormulaEntry(
        id = "electricity",
        subject = "Physical Sciences",
        topic = "Electrostatics & Circuits",
        name = "Coulomb's Law & Ohm's Law",
        formula = "F = kQ₁Q₂ / r²   |   V = IR   |   ε = I(R + r)   |   P = VI",
        notes = "k = 9.0 × 10⁹ N·m²·C⁻²",
    ),
    FormulaEntry(
        id = "waves",
        subject = "Physical Sciences",
        topic = "Waves & Quantum",
        name = "Wave Speed & Photoelectric Effect",
        formula = "v = fλ   |   E = hf = W₀ + ½mv_max²",
        notes = "c = 3.0 × 10⁸ m·s⁻¹   |   h = 6.63 × 10⁻³⁴ J·s",
    ),
    FormulaEntry(
        id = "chem",
        subject = "Physical Sciences",
        topic = "Chemistry & Stoichiometry",
        name = "Moles, Concentration & pH",
        formula = "n = m / M   |   c = n / V   |   pH = -log[H₃O⁺]",
        notes = "V_m (STP) = 22.4 dm³·mol⁻¹   |   N_A = 6.02 × 10²³ mol⁻¹",
    ),
)

private sealed interface CalcToken {
    data class Num(val value: Double) : CalcToken
    data class Ident(val value: String) : CalcToken
    data class Op(val value: String) : CalcToken
    data class Paren(val value: Char) : CalcToken
}

fun evaluateScientificExpression(
    rawExpr: String,
    isDegrees: Boolean,
    ansValue: Double,
): Double {
    val expr = rawExpr
        .replace("×", "*")
        .replace("÷", "/")
        .replace("−", "-")
        .replace("π", "pi")
        .replace("√", "sqrt")
        .trim()
    require(expr.isNotEmpty()) { "Empty expression" }

    val tokens = mutableListOf<CalcToken>()
    var i = 0
    while (i < expr.length) {
        val ch = expr[i]
        if (ch.isWhitespace()) {
            i++
            continue
        }
        if (ch.isDigit() || ch == '.') {
            val sb = StringBuilder()
            while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                sb.append(expr[i++])
            }
            if (i < expr.length && (expr[i] == 'e' || expr[i] == 'E') &&
                i + 1 < expr.length && (expr[i + 1].isDigit() || expr[i + 1] == '+' || expr[i + 1] == '-')
            ) {
                sb.append(expr[i++])
                if (expr[i] == '+' || expr[i] == '-') sb.append(expr[i++])
                while (i < expr.length && expr[i].isDigit()) sb.append(expr[i++])
            }
            val parsed = sb.toString().toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number")
            tokens.add(CalcToken.Num(parsed))
            continue
        }
        if (ch.isLetter()) {
            val sb = StringBuilder()
            while (i < expr.length && expr[i].isLetterOrDigit()) sb.append(expr[i++])
            when (val lower = sb.toString().lowercase()) {
                "pi" -> tokens.add(CalcToken.Num(PI))
                "e" -> tokens.add(CalcToken.Num(kotlin.math.E))
                "ans" -> tokens.add(CalcToken.Num(ansValue))
                else -> tokens.add(CalcToken.Ident(lower))
            }
            continue
        }
        if (ch == '(' || ch == ')') {
            tokens.add(CalcToken.Paren(ch))
            i++
            continue
        }
        if (ch in "+-*/^%") {
            tokens.add(CalcToken.Op(ch.toString()))
            i++
            continue
        }
        throw IllegalArgumentException("Unexpected symbol")
    }

    val expanded = mutableListOf<CalcToken>()
    for (curr in tokens) {
        val prev = expanded.lastOrNull()
        if (prev != null) {
            val prevProducesValue = prev is CalcToken.Num ||
                (prev is CalcToken.Paren && prev.value == ')') ||
                (prev is CalcToken.Op && prev.value == "%")
            val currStartsFactor = curr is CalcToken.Num ||
                curr is CalcToken.Ident ||
                (curr is CalcToken.Paren && curr.value == '(')
            if (prevProducesValue && currStartsFactor) {
                expanded.add(CalcToken.Op("*"))
            }
        }
        expanded.add(curr)
    }

    var pos = 0
    fun peek(): CalcToken? = expanded.getOrNull(pos)
    fun consume(): CalcToken = expanded[pos++]
    fun toRad(v: Double) = if (isDegrees) v * PI / 180.0 else v
    fun fromRad(v: Double) = if (isDegrees) v * 180.0 / PI else v

    lateinit var parseExpression: () -> Double

    fun parseUnary(): Double {
        val tok = peek()
        if (tok is CalcToken.Op && (tok.value == "+" || tok.value == "-")) {
            consume()
            val v = parseUnary()
            return if (tok.value == "-") -v else v
        }
        var primaryVal: Double
        val pTok = peek() ?: throw IllegalArgumentException("Unexpected end")
        primaryVal = when (pTok) {
            is CalcToken.Num -> {
                consume()
                pTok.value
            }
            is CalcToken.Paren if pTok.value == '(' -> {
                consume()
                val v = parseExpression()
                val close = consume()
                if (close !is CalcToken.Paren || close.value != ')') {
                    throw IllegalArgumentException("Missing )")
                }
                v
            }
            is CalcToken.Ident -> {
                consume()
                val arg = if (peek() is CalcToken.Paren && (peek() as CalcToken.Paren).value == '(') {
                    consume()
                    val v = parseExpression()
                    val close = consume()
                    if (close !is CalcToken.Paren || close.value != ')') {
                        throw IllegalArgumentException("Missing )")
                    }
                    v
                } else {
                    parseUnary()
                }
                when (pTok.value) {
                    "sin" -> sin(toRad(arg))
                    "cos" -> cos(toRad(arg))
                    "tan" -> tan(toRad(arg))
                    "asin" -> fromRad(asin(arg))
                    "acos" -> fromRad(acos(arg))
                    "atan" -> fromRad(atan(arg))
                    "sqrt" -> {
                        if (arg < 0) throw IllegalArgumentException("Domain error")
                        sqrt(arg)
                    }
                    "log" -> {
                        if (arg <= 0) throw IllegalArgumentException("Domain error")
                        log10(arg)
                    }
                    "ln" -> {
                        if (arg <= 0) throw IllegalArgumentException("Domain error")
                        ln(arg)
                    }
                    "abs" -> abs(arg)
                    else -> throw IllegalArgumentException("Unknown function")
                }
            }
            else -> throw IllegalArgumentException("Invalid syntax")
        }
        while (peek() is CalcToken.Op && (peek() as CalcToken.Op).value == "%") {
            consume()
            primaryVal /= 100.0
        }
        return primaryVal
    }

    fun parsePower(): Double {
        val base = parseUnary()
        val tok = peek()
        return if (tok is CalcToken.Op && tok.value == "^") {
            consume()
            base.pow(parsePower())
        } else {
            base
        }
    }

    fun parseTerm(): Double {
        var left = parsePower()
        while (peek() is CalcToken.Op && ((peek() as CalcToken.Op).value == "*" || (peek() as CalcToken.Op).value == "/")) {
            val op = (consume() as CalcToken.Op).value
            val right = parsePower()
            if (op == "*") {
                left *= right
            } else {
                if (right == 0.0) throw IllegalArgumentException("Division by zero")
                left /= right
            }
        }
        return left
    }

    parseExpression = {
        var left = parseTerm()
        while (peek() is CalcToken.Op && ((peek() as CalcToken.Op).value == "+" || (peek() as CalcToken.Op).value == "-")) {
            val op = (consume() as CalcToken.Op).value
            val right = parseTerm()
            left = if (op == "+") left + right else left - right
        }
        left
    }

    val result = parseExpression()
    if (pos < expanded.size || !result.isFinite()) {
        throw IllegalArgumentException("Invalid expression")
    }
    return if (abs(result) < 1e-12) 0.0 else result
}

fun formatCalcResult(value: Double): String {
    if (value == 0.0) return "0"
    val asLong = value.toLong()
    return if (abs(value - asLong.toDouble()) < 1e-10 && abs(value) < 1e12) {
        asLong.toString()
    } else {
        String.format(java.util.Locale.US, "%.8g", value).trimEnd('0').trimEnd('.')
    }
}
