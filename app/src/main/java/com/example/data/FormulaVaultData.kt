package com.example.data

import com.example.ui.components.MathExpr
import com.example.ui.components.mBrack
import com.example.ui.components.mFrac
import com.example.ui.components.mInt
import com.example.ui.components.mLim
import com.example.ui.components.mMatrix
import com.example.ui.components.mParen
import com.example.ui.components.mPow
import com.example.ui.components.mRow
import com.example.ui.components.mSqrt
import com.example.ui.components.mStack
import com.example.ui.components.mSub
import com.example.ui.components.mSubSup
import com.example.ui.components.mSum
import com.example.ui.components.mSym

enum class FormulaPriority(val rank: Int, val label: String) {
    MUST_KNOW(0, "Must-Know • 100% Staple"),
    STANDARD(1, "Standard"),
    RARE(2, "Rare / Edge Case")
}

data class FormulaItem(
    val id: String,
    val chapter: String,
    val title: String,
    val priority: FormulaPriority,
    val formula: MathExpr,
    val whenToUse: String,
    val keywords: List<String> = emptyList()
)

object FormulaVaultData {

    val chapters: List<String> = listOf(
        "Matrices & Determinants",
        "Continuity & Derivatives",
        "Commerce Calculus",
        "Integrals & Diff. Eq.",
        "Probability",
        "Bill of Exchange",
        "Partnership",
        "Annuity"
    )

    val allFormulas: List<FormulaItem> = listOf(
        // ==================== 1. MATRICES & DETERMINANTS ====================
        FormulaItem(
            id = "mat_inv_2x2",
            chapter = "Matrices & Determinants",
            title = "Inverse of a 2×2 Matrix",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mPow(mSym("A", italic = true), mSym("−1")),
                mSym(" = "),
                mFrac(mSym("1"), mSym("ad − bc")),
                mSym(" "),
                mMatrix(
                    listOf(
                        listOf(mSym("d", true), mSym("−b", true)),
                        listOf(mSym("−c", true), mSym("a", true))
                    )
                )
            ),
            whenToUse = "Swap the main diagonal (a ↔ d), negate the off-diagonal (b, c), and divide by ad − bc (must be ≠ 0).",
            keywords = listOf("matrix", "matrices", "inverse", "adjoint", "row transformation")
        ),
        FormulaItem(
            id = "mat_linear_sys",
            chapter = "Matrices & Determinants",
            title = "Matrix Method for Linear Equations",
            priority = FormulaPriority.MUST_KNOW,
            formula = mStack(
                mRow(mSym("AX = B", italic = true)),
                mRow(
                    mSym("X = ", italic = true),
                    mPow(mSym("A", italic = true), mSym("−1")),
                    mSym("B", italic = true)
                )
            ),
            whenToUse = "Use when asked to solve simultaneous equations using Matrix Inversion (always left-multiply by A⁻¹).",
            keywords = listOf("matrix", "equations", "linear", "solve", "inversion")
        ),
        FormulaItem(
            id = "mat_cramer",
            chapter = "Matrices & Determinants",
            title = "Cramer's Rule",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mSym("x = ", italic = true),
                mFrac(mSub(mSym("D"), mSym("x", true)), mSym("D")),
                mSym("   ,   y = ", italic = true),
                mFrac(mSub(mSym("D"), mSym("y", true)), mSym("D")),
                mSym("   (D ≠ 0)")
            ),
            whenToUse = "Fastest method to solve 2×2 or 3×3 systems using determinants; replace each variable's column with constants.",
            keywords = listOf("determinant", "cramer", "system", "equations")
        ),
        FormulaItem(
            id = "mat_det_2x2",
            chapter = "Matrices & Determinants",
            title = "Determinant of a 2×2 Matrix",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mMatrix(
                    listOf(
                        listOf(mSym("a", true), mSym("b", true)),
                        listOf(mSym("c", true), mSym("d", true))
                    ),
                    isDet = true
                ),
                mSym(" = ad − bc")
            ),
            whenToUse = "First step before checking invertibility or applying Cramer's Rule.",
            keywords = listOf("determinant", "2x2")
        ),
        FormulaItem(
            id = "mat_singular",
            chapter = "Matrices & Determinants",
            title = "Singular vs Non-Singular Matrix",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mSym("|A| = 0  ⇒  Singular (no inverse)")
            ),
            whenToUse = "Use when a problem asks to find an unknown constant k such that the matrix has no inverse.",
            keywords = listOf("singular", "inverse", "determinant", "unknown")
        ),
        FormulaItem(
            id = "mat_adj_prop",
            chapter = "Matrices & Determinants",
            title = "Adjoint Identity Property",
            priority = FormulaPriority.RARE,
            formula = mRow(
                mSym("A · adj(A) = |A| · I", italic = true)
            ),
            whenToUse = "Used in proof questions or objective MCQs asking to evaluate A · adj(A) without multiplying manually.",
            keywords = listOf("adjoint", "identity", "property")
        ),

        // ==================== 2. CONTINUITY & DERIVATIVES ====================
        FormulaItem(
            id = "der_power_chain",
            chapter = "Continuity & Derivatives",
            title = "Power Rule & Chain Rule",
            priority = FormulaPriority.MUST_KNOW,
            formula = mStack(
                mRow(
                    mFrac(mSym("d"), mSym("dx")),
                    mSym(" "),
                    mPow(mSym("x", true), mSym("n", true)),
                    mSym(" = n "),
                    mPow(mSym("x", true), mSym("n−1", true))
                ),
                mRow(
                    mFrac(mSym("dy"), mSym("dx")),
                    mSym(" = "),
                    mFrac(mSym("dy"), mSym("du")),
                    mSym(" · "),
                    mFrac(mSym("du"), mSym("dx"))
                )
            ),
            whenToUse = "Use Chain Rule whenever a function is nested inside another (e.g. (3x + 5)⁴ or eˣ²).",
            keywords = listOf("derivative", "differentiation", "chain", "power")
        ),
        FormulaItem(
            id = "der_prod_quot",
            chapter = "Continuity & Derivatives",
            title = "Product Rule & Quotient Rule",
            priority = FormulaPriority.MUST_KNOW,
            formula = mStack(
                mRow(
                    mFrac(mSym("d"), mSym("dx")),
                    mParen(mSym("uv", true)),
                    mSym(" = u"),
                    mFrac(mSym("dv"), mSym("dx")),
                    mSym(" + v"),
                    mFrac(mSym("du"), mSym("dx"))
                ),
                mRow(
                    mFrac(mSym("d"), mSym("dx")),
                    mParen(mFrac(mSym("u", true), mSym("v", true))),
                    mSym(" = "),
                    mFrac(
                        mRow(mSym("v"), mFrac(mSym("du"), mSym("dx")), mSym(" − u"), mFrac(mSym("dv"), mSym("dx"))),
                        mPow(mSym("v", true), mSym("2"))
                    )
                )
            ),
            whenToUse = "Product Rule when two x-terms multiply; Quotient Rule when one x-term divides another (keep v² below).",
            keywords = listOf("product", "quotient", "derivative", "differentiation")
        ),
        FormulaItem(
            id = "der_log",
            chapter = "Continuity & Derivatives",
            title = "Logarithmic Differentiation",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mSym("y = "),
                mPow(mSym("f(x)", true), mSym("g(x)", true)),
                mSym("  ⇒  "),
                mFrac(mSym("1"), mSym("y")),
                mFrac(mSym("dy"), mSym("dx")),
                mSym(" = g′(x) ln f(x) + g(x) "),
                mFrac(mSym("f′(x)"), mSym("f(x)"))
            ),
            whenToUse = "Use when BOTH the base AND the exponent contain x (like xˣ) — take ln on both sides first!",
            keywords = listOf("logarithmic", "log", "exponent", "differentiation")
        ),
        FormulaItem(
            id = "der_cont",
            chapter = "Continuity & Derivatives",
            title = "Continuity Condition at x = a",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mLim(mSym("x → a⁻")),
                mSym("f(x) = "),
                mLim(mSym("x → a⁺")),
                mSym("f(x) = f(a)")
            ),
            whenToUse = "To check or prove a piecewise function is continuous at a break-point x = a (LHL = RHL = Value).",
            keywords = listOf("continuity", "limit", "lhl", "rhl")
        ),
        FormulaItem(
            id = "der_param",
            chapter = "Continuity & Derivatives",
            title = "Parametric Derivative",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mFrac(mSym("dy"), mSym("dx")),
                mSym(" = "),
                mFrac(
                    mFrac(mSym("dy"), mSym("dt")),
                    mFrac(mSym("dx"), mSym("dt"))
                ),
                mSym("  ("),
                mFrac(mSym("dx"), mSym("dt")),
                mSym(" ≠ 0)")
            ),
            whenToUse = "Use when x and y are both given separately in terms of a third parameter t.",
            keywords = listOf("parametric", "derivative", "differentiation")
        ),
        FormulaItem(
            id = "der_second_order",
            chapter = "Continuity & Derivatives",
            title = "Second-Order Test (Maxima / Minima)",
            priority = FormulaPriority.RARE,
            formula = mStack(
                mRow(mSym("f′(c) = 0  &  f″(c) < 0  ⇒  Local Max")),
                mRow(mSym("f′(c) = 0  &  f″(c) > 0  ⇒  Local Min"))
            ),
            whenToUse = "Think opposite of the sign: negative second derivative bends downward (peak/max), positive bends upward (min).",
            keywords = listOf("maxima", "minima", "second order", "implicit")
        ),

        // ==================== 3. COMMERCE CALCULUS ====================
        FormulaItem(
            id = "com_marginal",
            chapter = "Commerce Calculus",
            title = "Marginal Cost (MC) & Marginal Revenue (MR)",
            priority = FormulaPriority.MUST_KNOW,
            formula = mStack(
                mRow(mSym("MC = "), mFrac(mSym("dC"), mSym("dx"))),
                mRow(mSym("MR = "), mFrac(mSym("dR"), mSym("dx")), mSym("   where R = p · x"))
            ),
            whenToUse = "Always differentiate Total Cost (C) or Total Revenue (R = Price × Quantity) with respect to output x.",
            keywords = listOf("marginal", "cost", "revenue", "commerce", "derivative")
        ),
        FormulaItem(
            id = "com_elasticity",
            chapter = "Commerce Calculus",
            title = "Price Elasticity of Demand (η)",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mSym("η = −"),
                mFrac(mSym("p", true), mSym("x", true)),
                mSym(" · "),
                mFrac(mSym("dx"), mSym("dp"))
            ),
            whenToUse = "Keep the minus sign so η is positive for normal demand. Elastic if η > 1, Unitary if η = 1, Inelastic if η < 1.",
            keywords = listOf("elasticity", "demand", "price", "commerce", "application")
        ),
        FormulaItem(
            id = "com_profit_max",
            chapter = "Commerce Calculus",
            title = "Profit Maximization Condition",
            priority = FormulaPriority.MUST_KNOW,
            formula = mStack(
                mRow(mSym("P(x) = R(x) − C(x)")),
                mRow(mSym("MR = MC   and   "), mFrac(mRow(mPow(mSym("d"), mSym("2")), mSym("P")), mRow(mSym("d"), mPow(mSym("x"), mSym("2")))), mSym(" < 0"))
            ),
            whenToUse = "Solve MR = MC for output x, then verify P″(x) < 0 to prove that output maximizes profit.",
            keywords = listOf("profit", "maxima", "marginal", "commerce")
        ),
        FormulaItem(
            id = "com_avg",
            chapter = "Commerce Calculus",
            title = "Average Cost & Average Revenue",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mSym("AC = "),
                mFrac(mSym("C(x)"), mSym("x")),
                mSym("   ,   AR = "),
                mFrac(mSym("R(x)"), mSym("x")),
                mSym(" = p")
            ),
            whenToUse = "Divide Total Cost or Total Revenue by quantity x (do NOT differentiate!).",
            keywords = listOf("average", "cost", "revenue")
        ),
        FormulaItem(
            id = "com_min_ac",
            chapter = "Commerce Calculus",
            title = "Minimum Average Cost Identity",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mFrac(mSym("d(AC)"), mSym("dx")),
                mSym(" = 0  ⟺  MC = AC")
            ),
            whenToUse = "Classic board proof: at the output where Average Cost hits its minimum, Marginal Cost equals Average Cost.",
            keywords = listOf("minimum", "average cost", "marginal cost")
        ),
        FormulaItem(
            id = "com_cs",
            chapter = "Commerce Calculus",
            title = "Consumer's Surplus (CS)",
            priority = FormulaPriority.RARE,
            formula = mRow(
                mSym("CS = "),
                mInt(mSym("0"), mSub(mSym("x"), mSym("0"))),
                mSym(" f(x) dx − "),
                mSub(mSym("p"), mSym("0")),
                mSub(mSym("x"), mSym("0"))
            ),
            whenToUse = "Used when demand curve p = f(x) and market equilibrium (x₀, p₀) are given.",
            keywords = listOf("consumer", "surplus", "definite integral")
        ),

        // ==================== 4. INTEGRALS & DIFF. EQ. ====================
        FormulaItem(
            id = "int_parts",
            chapter = "Integrals & Diff. Eq.",
            title = "Integration by Parts — LIATE Rule",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mInt(),
                mSym("u v dx = u "),
                mInt(),
                mSym("v dx − "),
                mInt(),
                mBrack(mRow(mFrac(mSym("du"), mSym("dx")), mInt(), mSym("v dx"))),
                mSym(" dx")
            ),
            whenToUse = "When two different function types multiply (e.g. x · eˣ or x · ln x). Pick u by LIATE: Log, Inverse, Algebraic, Trig, Exp.",
            keywords = listOf("integration", "parts", "liate", "indefinite")
        ),
        FormulaItem(
            id = "int_quad_frac",
            chapter = "Integrals & Diff. Eq.",
            title = "Standard Quadratic Fraction",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mInt(),
                mFrac(mSym("dx"), mRow(mPow(mSym("x"), mSym("2")), mSym(" − "), mPow(mSym("a"), mSym("2")))),
                mSym(" = "),
                mFrac(mSym("1"), mSym("2a")),
                mSym(" ln "),
                mMatrix(listOf(listOf(mFrac(mSym("x − a"), mSym("x + a")))), isDet = true),
                mSym(" + c")
            ),
            whenToUse = "Complete the square first! Remember: x² − a² has (x − a) on top; a² − x² flips it to (a + x) / (a − x).",
            keywords = listOf("integral", "fraction", "quadratic", "substitution")
        ),
        FormulaItem(
            id = "int_basic",
            chapter = "Integrals & Diff. Eq.",
            title = "Power, Reciprocal & Exponential Rules",
            priority = FormulaPriority.MUST_KNOW,
            formula = mStack(
                mRow(mInt(), mPow(mSym("x"), mSym("n")), mSym(" dx = "), mFrac(mPow(mSym("x"), mSym("n+1")), mSym("n+1")), mSym(" + c   (n ≠ −1)")),
                mRow(mInt(), mFrac(mSym("1"), mSym("x")), mSym(" dx = ln|x| + c     "), mInt(), mPow(mSym("e"), mSym("ax")), mSym(" dx = "), mFrac(mPow(mSym("e"), mSym("ax")), mSym("a")), mSym(" + c"))
            ),
            whenToUse = "Your everyday core toolkit. Never forget the constant + c on indefinite integrals!",
            keywords = listOf("integral", "power", "exponential", "basic")
        ),
        FormulaItem(
            id = "int_definite",
            chapter = "Integrals & Diff. Eq.",
            title = "Fundamental Theorem (Definite Integral)",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mInt(mSym("a"), mSym("b")),
                mSym(" f(x) dx = F(b) − F(a)")
            ),
            whenToUse = "Integrate normally, plug in UPPER limit (b) first, subtract LOWER limit (a). Do NOT write + c.",
            keywords = listOf("definite", "integral", "limits", "area")
        ),
        FormulaItem(
            id = "int_sqrt_std",
            chapter = "Integrals & Diff. Eq.",
            title = "Square-Root Standard Integral",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mInt(),
                mFrac(mSym("dx"), mSqrt(mRow(mPow(mSym("x"), mSym("2")), mSym(" ± "), mPow(mSym("a"), mSym("2"))))),
                mSym(" = ln "),
                mMatrix(
                    listOf(listOf(mRow(mSym("x + "), mSqrt(mRow(mPow(mSym("x"), mSym("2")), mSym(" ± "), mPow(mSym("a"), mSym("2"))))))),
                    isDet = true
                ),
                mSym(" + c")
            ),
            whenToUse = "Notice the sign inside the root stays IDENTICAL on both sides — ideal for square-root denominators without a² − x².",
            keywords = listOf("square root", "integral", "standard")
        ),
        FormulaItem(
            id = "de_linear",
            chapter = "Integrals & Diff. Eq.",
            title = "Linear Differential Equation (I.F.)",
            priority = FormulaPriority.STANDARD,
            formula = mStack(
                mRow(mFrac(mSym("dy"), mSym("dx")), mSym(" + P y = Q   ⇒   I.F. = "), mPow(mSym("e"), mRow(mInt(), mSym("P dx")))),
                mRow(mSym("y · (I.F.) = "), mInt(), mSym("Q · (I.F.) dx + c"))
            ),
            whenToUse = "Use when y appears linearly to the 1st power. Get coefficient of dy/dx equal to 1 before finding P.",
            keywords = listOf("differential equation", "linear", "integrating factor")
        ),
        FormulaItem(
            id = "de_separable",
            chapter = "Integrals & Diff. Eq.",
            title = "Variable Separable Form",
            priority = FormulaPriority.RARE,
            formula = mRow(
                mInt(),
                mFrac(mSym("dy"), mSym("g(y)")),
                mSym(" = "),
                mInt(),
                mSym("f(x) dx + c")
            ),
            whenToUse = "Always check this first — if all y terms can move to dy and all x terms to dx, just integrate both sides!",
            keywords = listOf("differential", "separable", "order", "degree")
        ),

        // ==================== 5. PROBABILITY ====================
        FormulaItem(
            id = "prob_binom_pmf",
            chapter = "Probability",
            title = "Binomial Distribution Probability",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mSym("P(X = r) = "),
                mSubSup(mSym("C"), mSym("r"), mSym("n")),
                mSym(" "),
                mPow(mSym("p"), mSym("r")),
                mPow(mSym("q"), mSym("n−r")),
                mSym("   (p + q = 1)")
            ),
            whenToUse = "Use for fixed number of independent trials (n) with only two outcomes: success (p) or failure (q).",
            keywords = listOf("binomial", "probability", "distribution", "trials")
        ),
        FormulaItem(
            id = "prob_ev_var",
            chapter = "Probability",
            title = "Expected Value & Variance (Discrete RV)",
            priority = FormulaPriority.MUST_KNOW,
            formula = mStack(
                mRow(mSym("E(X) = "), mSum(), mSub(mSym("x"), mSym("i")), mSub(mSym("p"), mSym("i"))),
                mRow(mSym("Var(X) = "), mSum(), mSubSup(mSym("x"), mSym("i"), mSym("2")), mSub(mSym("p"), mSym("i")), mSym(" − "), mPow(mBrack(mSym("E(X)")), mSym("2")))
            ),
            whenToUse = "Build a probability distribution table first; verify ∑pᵢ = 1 before computing E(X) and Var(X).",
            keywords = listOf("expected value", "variance", "random variable", "probability")
        ),
        FormulaItem(
            id = "prob_binom_mv",
            chapter = "Probability",
            title = "Binomial Mean & Variance",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mSym("Mean = np   ,   Var = npq   ,   SD = "),
                mSqrt(mSym("npq"))
            ),
            whenToUse = "Quick shortcut when Mean and Variance are given to solve for n, p, and q (remember q = Var ÷ Mean).",
            keywords = listOf("binomial", "mean", "variance", "sd")
        ),
        FormulaItem(
            id = "prob_cond",
            chapter = "Probability",
            title = "Conditional Probability",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mSym("P(A | B) = "),
                mFrac(mSym("P(A ∩ B)"), mSym("P(B)"))
            ),
            whenToUse = "Look for keywords like 'given that', 'if it is known that', or 'assuming B occurred' — put B in denominator.",
            keywords = listOf("conditional", "probability", "given")
        ),
        FormulaItem(
            id = "prob_bayes",
            chapter = "Probability",
            title = "Bayes' Theorem",
            priority = FormulaPriority.RARE,
            formula = mRow(
                mSym("P("), mSub(mSym("E"), mSym("i")), mSym(" | A) = "),
                mFrac(
                    mRow(mSym("P("), mSub(mSym("E"), mSym("i")), mSym(")·P(A|"), mSub(mSym("E"), mSym("i")), mSym(")")),
                    mRow(mSum(), mSym("P("), mSub(mSym("E"), mSym("k")), mSym(")·P(A|"), mSub(mSym("E"), mSym("k")), mSym(")"))
                )
            ),
            whenToUse = "Reverse probability: the outcome A already happened and you're asked which cause/bag/machine produced it.",
            keywords = listOf("bayes", "theorem", "reverse probability")
        ),

        // ==================== 6. BILL OF EXCHANGE ====================
        FormulaItem(
            id = "boe_bd",
            chapter = "Bill of Exchange",
            title = "Banker's Discount (BD)",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mSym("BD = "),
                mFrac(mSym("FV × n × r"), mSym("100"))
            ),
            whenToUse = "Simple interest calculated on the FULL Face Value (FV) for unexpired time n (in years! days ÷ 365).",
            keywords = listOf("bill", "exchange", "banker", "discount", "commission", "brokerage")
        ),
        FormulaItem(
            id = "boe_td",
            chapter = "Bill of Exchange",
            title = "True Discount (TD) & Present Worth (PW)",
            priority = FormulaPriority.MUST_KNOW,
            formula = mStack(
                mRow(mSym("TD = "), mFrac(mSym("PW × n × r"), mSym("100")), mSym(" = FV − PW")),
                mRow(mSym("FV = PW "), mParen(mRow(mSym("1 + "), mFrac(mSym("n × r"), mSym("100")))))
            ),
            whenToUse = "Interest calculated on Present Worth (NOT Face Value). Always convert days to years by dividing by 365.",
            keywords = listOf("true discount", "present worth", "bill", "face value")
        ),
        FormulaItem(
            id = "boe_cv",
            chapter = "Bill of Exchange",
            title = "Cash Value of the Bill",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mSym("CV = FV − BD")
            ),
            whenToUse = "The actual money the bank pays you today when you discount a bill before maturity (add 3 grace days for due date!).",
            keywords = listOf("cash value", "bill", "grace days", "due date")
        ),
        FormulaItem(
            id = "boe_bg",
            chapter = "Bill of Exchange",
            title = "Banker's Gain (BG)",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mSym("BG = BD − TD = "),
                mFrac(mSym("TD × n × r"), mSym("100"))
            ),
            whenToUse = "Extra profit earned by the bank — equals simple interest on True Discount for the unexpired period.",
            keywords = listOf("banker gain", "bg", "bd", "td")
        ),
        FormulaItem(
            id = "boe_fv_rel",
            chapter = "Bill of Exchange",
            title = "Face Value Directly from BD & TD",
            priority = FormulaPriority.RARE,
            formula = mRow(
                mSym("FV = "),
                mFrac(mSym("BD × TD"), mSym("BD − TD"))
            ),
            whenToUse = "Shortcut when a question gives you BD and TD directly with NO interest rate r or time n!",
            keywords = listOf("face value", "bd", "td", "shortcut")
        ),

        // ==================== 7. PARTNERSHIP ====================
        FormulaItem(
            id = "part_ratio",
            chapter = "Partnership",
            title = "Profit-Sharing Ratio (Capital × Time)",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mSub(mSym("P"), mSym("1")),
                mSym(" : "),
                mSub(mSym("P"), mSym("2")),
                mSym(" = "),
                mParen(mRow(mSub(mSym("C"), mSym("1")), mSym(" × "), mSub(mSym("T"), mSym("1")))),
                mSym(" : "),
                mParen(mRow(mSub(mSym("C"), mSym("2")), mSym(" × "), mSub(mSym("T"), mSym("2"))))
            ),
            whenToUse = "Multiply each partner's invested capital by the exact months it remained in the business, then simplify.",
            keywords = listOf("partnership", "profit", "capital", "ratio", "time")
        ),
        FormulaItem(
            id = "part_super",
            chapter = "Partnership",
            title = "Goodwill — Super Profit Method",
            priority = FormulaPriority.MUST_KNOW,
            formula = mStack(
                mRow(mSym("Super Profit = Avg Profit − Normal Profit")),
                mRow(mSym("Goodwill = Super Profit × Years’ Purchase"))
            ),
            whenToUse = "First compute Normal Profit = Capital Employed × (NRR / 100), subtract from Avg Profit, then multiply by years.",
            keywords = listOf("goodwill", "super profit", "partnership")
        ),
        FormulaItem(
            id = "part_sac",
            chapter = "Partnership",
            title = "Sacrifice & Gain Ratio",
            priority = FormulaPriority.STANDARD,
            formula = mStack(
                mRow(mSym("Sacrifice = Old Share − New Share")),
                mRow(mSym("Gain = New Share − Old Share"))
            ),
            whenToUse = "Sacrifice Ratio on Admission of a partner; Gain Ratio on Retirement or Death of a partner.",
            keywords = listOf("sacrifice", "gain", "admission", "retirement")
        ),
        FormulaItem(
            id = "part_avg",
            chapter = "Partnership",
            title = "Goodwill — Average Profit Method",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mSym("Goodwill = "),
                mFrac(mSum(mSym("Past Profits")), mSym("No. of Years")),
                mSym(" × Years’ Purchase")
            ),
            whenToUse = "Use when normal rate of return (NRR) is NOT provided — just average the past years' profits.",
            keywords = listOf("average profit", "goodwill", "partnership")
        ),
        FormulaItem(
            id = "part_cap",
            chapter = "Partnership",
            title = "Capitalisation Method Goodwill",
            priority = FormulaPriority.RARE,
            formula = mRow(
                mSym("Goodwill = "),
                mFrac(mSym("Super Profit × 100"), mSym("NRR"))
            ),
            whenToUse = "Use only when explicitly asked for Capitalisation of Super Profit or Average Profit.",
            keywords = listOf("capitalisation", "goodwill", "nrr")
        ),

        // ==================== 8. ANNUITY ====================
        FormulaItem(
            id = "ann_fv",
            chapter = "Annuity",
            title = "Future Value of Ordinary Annuity (A)",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mSym("A = "),
                mFrac(mSym("C"), mSym("i")),
                mBrack(mRow(mPow(mParen(mSym("1 + i")), mSym("n")), mSym(" − 1"))),
                mSym("   (i = "),
                mFrac(mSym("r"), mSym("100")),
                mSym(")")
            ),
            whenToUse = "Use when equal payments C are made at the END of each period and you want the total accumulated amount later.",
            keywords = listOf("annuity", "future value", "accumulated", "ordinary", "insurance")
        ),
        FormulaItem(
            id = "ann_pv",
            chapter = "Annuity",
            title = "Present Value of Ordinary Annuity (P)",
            priority = FormulaPriority.MUST_KNOW,
            formula = mRow(
                mSym("P = "),
                mFrac(mSym("C"), mSym("i")),
                mBrack(mRow(mSym("1 − "), mPow(mParen(mSym("1 + i")), mSym("−n"))))
            ),
            whenToUse = "Use for LOANS, EMIs, or finding today's lump-sum value of future equal END-of-year installments.",
            keywords = listOf("annuity", "present value", "loan", "emi", "insurance")
        ),
        FormulaItem(
            id = "ann_due",
            chapter = "Annuity",
            title = "Annuity Due (Immediate / Start of Year)",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mSub(mSym("A"), mSym("due")),
                mSym(" = "),
                mFrac(mSym("C (1 + i)"), mSym("i")),
                mBrack(mRow(mPow(mParen(mSym("1 + i")), mSym("n")), mSym(" − 1")))
            ),
            whenToUse = "Spot keywords 'beginning of each year' or 'annuity due' — simply multiply ordinary annuity by (1 + i)!",
            keywords = listOf("annuity due", "beginning", "immediate")
        ),
        FormulaItem(
            id = "ann_sink",
            chapter = "Annuity",
            title = "Sinking Fund Installment (C)",
            priority = FormulaPriority.STANDARD,
            formula = mRow(
                mSym("C = "),
                mFrac(mSym("A · i"), mRow(mPow(mParen(mSym("1 + i")), mSym("n")), mSym(" − 1")))
            ),
            whenToUse = "Use when a firm knows the target future replacement cost A and needs to solve for each annual deposit C.",
            keywords = listOf("sinking fund", "installment", "annuity")
        ),
        FormulaItem(
            id = "ann_perp",
            chapter = "Annuity",
            title = "Present Value of Perpetuity",
            priority = FormulaPriority.RARE,
            formula = mRow(
                mSym("P = "),
                mFrac(mSym("C"), mSym("i"))
            ),
            whenToUse = "When equal payments continue FOREVER (n → ∞), like endowments or permanent scholarships.",
            keywords = listOf("perpetuity", "forever", "annuity")
        )
    )

    /**
     * Detects which chapter matches today's scheduled 7:00 AM Maths topic for the
     * Morning Warm-Up Banner on the Formula Vault screen.
     */
    fun detectChapterForMathsFocus(mathsFocus: String): String {
        val text = mathsFocus.lowercase()
        return when {
            "matrix" in text || "matrices" in text || "determinant" in text || "cramer" in text -> "Matrices & Determinants"
            "elasticity" in text || "marginal" in text || "profit" in text || "cost" in text || "revenue" in text || "maxima" in text -> "Commerce Calculus"
            "continuity" in text || "differentiat" in text || "derivative" in text || "implicit" in text || "parametric" in text -> "Continuity & Derivatives"
            "integrat" in text || "differential equation" in text || "area under" in text -> "Integrals & Diff. Eq."
            "probab" in text || "binomial" in text || "bayes" in text -> "Probability"
            "bill" in text || "commission" in text || "brokerage" in text || "discount" in text -> "Bill of Exchange"
            "partner" in text || "goodwill" in text -> "Partnership"
            "annuit" in text || "insurance" in text || "sinking" in text -> "Annuity"
            else -> "Matrices & Determinants"
        }
    }

    fun formulasForChapter(chapter: String): List<FormulaItem> {
        return allFormulas
            .filter { it.chapter == chapter }
            .sortedBy { it.priority.rank }
    }
}
