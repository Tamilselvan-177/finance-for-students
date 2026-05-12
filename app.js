const {
  Document, Packer, Paragraph, TextRun, Table, TableRow, TableCell,
  Header, Footer, AlignmentType, HeadingLevel, BorderStyle, WidthType,
  ShadingType, VerticalAlign, PageNumber, PageBreak, LevelFormat,
  TabStopType, TabStopPosition
} = require('docx');
const fs = require('fs');

const border = { style: BorderStyle.SINGLE, size: 1, color: "CCCCCC" };
const borders = { top: border, bottom: border, left: border, right: border };
const noBorder = { style: BorderStyle.NONE, size: 0, color: "FFFFFF" };
const noBorders = { top: noBorder, bottom: noBorder, left: noBorder, right: noBorder };

const headerBorder = { style: BorderStyle.SINGLE, size: 4, color: "1B4F72" };
const headerBorders = { top: noBorder, bottom: headerBorder, left: noBorder, right: noBorder };

const CONTENT_WIDTH = 9360; // US Letter 1" margins

function cell(text, shade, width, bold = false, center = false, colSpan = 1) {
  return new TableCell({
    borders,
    width: { size: width, type: WidthType.DXA },
    shading: shade ? { fill: shade, type: ShadingType.CLEAR } : undefined,
    margins: { top: 80, bottom: 80, left: 120, right: 120 },
    columnSpan: colSpan,
    verticalAlign: VerticalAlign.CENTER,
    children: [new Paragraph({
      alignment: center ? AlignmentType.CENTER : AlignmentType.LEFT,
      children: [new TextRun({ text, bold, font: "Arial", size: 20 })]
    })]
  });
}

function cellMultiLine(paragraphs, shade, width) {
  return new TableCell({
    borders,
    width: { size: width, type: WidthType.DXA },
    shading: shade ? { fill: shade, type: ShadingType.CLEAR } : undefined,
    margins: { top: 80, bottom: 80, left: 120, right: 120 },
    children: paragraphs
  });
}

function hrow(cells) { return new TableRow({ children: cells }); }

function heading1(text) {
  return new Paragraph({
    heading: HeadingLevel.HEADING_1,
    spacing: { before: 360, after: 180 },
    children: [new TextRun({ text, bold: true, size: 32, font: "Arial", color: "1B4F72" })]
  });
}

function heading2(text) {
  return new Paragraph({
    heading: HeadingLevel.HEADING_2,
    spacing: { before: 240, after: 120 },
    children: [new TextRun({ text, bold: true, size: 26, font: "Arial", color: "1B4F72" })]
  });
}

function para(text, opts = {}) {
  return new Paragraph({
    alignment: opts.center ? AlignmentType.CENTER : AlignmentType.JUSTIFIED,
    spacing: { before: 80, after: 80 },
    children: [new TextRun({ text, font: "Arial", size: 20, bold: opts.bold, italic: opts.italic, color: opts.color })]
  });
}

function blankLine() {
  return new Paragraph({ children: [new TextRun({ text: "", size: 20 })] });
}

function pageBreak() {
  return new Paragraph({ children: [new PageBreak()] });
}

function chapterHeader(num, title, subtitle) {
  return new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [CONTENT_WIDTH],
    rows: [hrow([new TableCell({
      borders: noBorders,
      shading: { fill: "1B4F72", type: ShadingType.CLEAR },
      margins: { top: 160, bottom: 160, left: 200, right: 200 },
      width: { size: CONTENT_WIDTH, type: WidthType.DXA },
      children: [
        new Paragraph({ children: [new TextRun({ text: `CHAPTER ${num}`, bold: true, size: 24, font: "Arial", color: "FFFFFF" })] }),
        new Paragraph({ children: [new TextRun({ text: title, bold: true, size: 28, font: "Arial", color: "FFFFFF" })] }),
        new Paragraph({ children: [new TextRun({ text: subtitle, size: 18, font: "Arial", color: "D5E8F0", italic: true })] }),
      ]
    })])]
  });
}

function bulletPara(text) {
  return new Paragraph({
    numbering: { reference: "bullets", level: 0 },
    spacing: { before: 40, after: 40 },
    children: [new TextRun({ text, font: "Arial", size: 20 })]
  });
}

function boxedPara(text) {
  return new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [CONTENT_WIDTH],
    rows: [hrow([new TableCell({
      borders: { top: headerBorder, bottom: headerBorder, left: headerBorder, right: headerBorder },
      shading: { fill: "EBF5FB", type: ShadingType.CLEAR },
      margins: { top: 120, bottom: 120, left: 160, right: 160 },
      width: { size: CONTENT_WIDTH, type: WidthType.DXA },
      children: [new Paragraph({
        alignment: AlignmentType.JUSTIFIED,
        children: [new TextRun({ text, font: "Arial", size: 20 })]
      })]
    })])]
  });
}

// ─── TITLE PAGE ───────────────────────────────────────────────────────────────
const titlePage = [
  blankLine(), blankLine(),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "FinanceForStudent", bold: true, size: 56, font: "Arial", color: "1B4F72" })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "Gamified Financial Literacy & Tracking Platform", bold: true, size: 32, font: "Arial", color: "2E86C1" })] }),
  blankLine(),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "A MINI PROJECT REPORT FOR THE COURSE", size: 22, font: "Arial", italic: true })] }),
  blankLine(),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "GE 23627  DESIGN THINKING AND INNOVATION", bold: true, size: 26, font: "Arial" })] }),
  blankLine(), blankLine(),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "Submitted by", size: 22, font: "Arial", italic: true })] }),
  blankLine(),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "Team 10", bold: true, size: 28, font: "Arial" })] }),
  blankLine(),
  new Table({
    width: { size: 6000, type: WidthType.DXA },
    columnWidths: [4000, 2000],
    rows: [
      hrow([cell("Team Member Name", "D5E8F0", 4000, true), cell("Register Number", "D5E8F0", 2000, true, true)]),
      hrow([cell("(Member 1)", null, 4000), cell("(Reg. No.)", null, 2000, false, true)]),
      hrow([cell("(Member 2)", null, 4000), cell("(Reg. No.)", null, 2000, false, true)]),
      hrow([cell("(Member 3)", null, 4000), cell("(Reg. No.)", null, 2000, false, true)]),
      hrow([cell("(Member 4)", null, 4000), cell("(Reg. No.)", null, 2000, false, true)]),
    ]
  }),
  blankLine(),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "III YEAR  B.Tech", bold: true, size: 24, font: "Arial" })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "in", size: 20, font: "Arial", italic: true })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "ARTIFICIAL INTELLIGENCE AND DATA SCIENCE", bold: true, size: 24, font: "Arial" })] }),
  blankLine(),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "DEPARTMENT OF COMPUTER SCIENCE AND ENGINEERING", bold: true, size: 22, font: "Arial" })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "RAJLAKSHMI ENGINEERING COLLEGE", bold: true, size: 24, font: "Arial" })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "THANDALAM, CHENNAI 602 105", size: 22, font: "Arial" })] }),
  blankLine(),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "MAY 2026", bold: true, size: 24, font: "Arial" })] }),
  pageBreak(),
];

// ─── BONAFIDE CERTIFICATE ──────────────────────────────────────────────────────
const bonafide = [
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 240, after: 240 }, children: [new TextRun({ text: "BONAFIDE CERTIFICATE", bold: true, size: 32, font: "Arial", color: "1B4F72" })] }),
  para('Certified that the mini project titled "FinanceForStudent — Gamified Financial Literacy & Tracking Platform" is the bonafide work carried out by the students of Team 10 under my supervision. This project has been completed in partial fulfilment of the requirements of the course GE23627 – Design Thinking and Innovation, promoting project-based learning and practical application of design principles.'),
  blankLine(),
  para('Certified further that, to the best of my knowledge and belief, the work reported herein is original and does not form part of any other project, report, or work submitted previously for any academic award.'),
  blankLine(),
  new Paragraph({ spacing: { before: 120, after: 80 }, children: [new TextRun({ text: "This project contributes toward achieving the following Sustainable Development Goals (SDGs):", bold: true, font: "Arial", size: 20 })] }),
  blankLine(),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [1560, 2400, 5400],
    rows: [
      hrow([cell("SDG Number", "1B4F72", 1560, true), cell("SDG Title", "1B4F72", 2400, true), cell("How This Project Contributes", "1B4F72", 5400, true)].map((c, i) => {
        // Override text color to white for header
        const widths = [1560, 2400, 5400];
        return new TableCell({
          borders,
          width: { size: widths[i], type: WidthType.DXA },
          shading: { fill: "1B4F72", type: ShadingType.CLEAR },
          margins: { top: 80, bottom: 80, left: 120, right: 120 },
          children: [new Paragraph({ children: [new TextRun({ text: ["SDG Number", "SDG Title", "How This Project Contributes"][i], bold: true, font: "Arial", size: 20, color: "FFFFFF" })] })]
        });
      })),
      hrow([cell("SDG 1", "FEF9E7", 1560), cell("No Poverty", "FEF9E7", 2400), cell("Building financial discipline among students reduces monetary stress and fosters savings habits that prevent financial hardship in early careers.", "FEF9E7", 5400)]),
      hrow([cell("SDG 4", "EBF5FB", 1560), cell("Quality Education", "EBF5FB", 2400), cell("Integrates financial literacy lessons and quizzes into a gamified RPG curriculum, enabling students to learn money management alongside their academics.", "EBF5FB", 5400)]),
      hrow([cell("SDG 8", "E9F7EF", 1560), cell("Decent Work and Economic Growth", "E9F7EF", 2400), cell("Equips students with savings targets and expense tracking habits required for sustainable economic participation and productive careers.", "E9F7EF", 5400)]),
      hrow([cell("SDG 10", "F4ECF7", 1560), cell("Reduced Inequalities", "F4ECF7", 2400), cell("Provides an equal-access digital platform for all college students regardless of financial background to develop sound money management skills.", "F4ECF7", 5400)]),
    ]
  }),
  blankLine(),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [1872, 5616, 1872],
    rows: [
      hrow([cell("Role", "D5E8F0", 1872, true), cell("Name and Signature", "D5E8F0", 5616, true), cell("Date", "D5E8F0", 1872, true, true)]),
      hrow([cell("Student 1", null, 1872), cell("", null, 5616), cell("", null, 1872)]),
      hrow([cell("Student 2", null, 1872), cell("", null, 5616), cell("", null, 1872)]),
      hrow([cell("Student 3", null, 1872), cell("", null, 5616), cell("", null, 1872)]),
      hrow([cell("Student 4", null, 1872), cell("", null, 5616), cell("", null, 1872)]),
      hrow([cell("Supervisor", null, 1872), cell("", null, 5616), cell("", null, 1872)]),
      hrow([cell("Examiner 1", null, 1872), cell("", null, 5616), cell("", null, 1872)]),
      hrow([cell("Examiner 2", null, 1872), cell("", null, 5616), cell("", null, 1872)]),
    ]
  }),
  pageBreak(),
];

const abstract = [
  new Paragraph({
    alignment: AlignmentType.CENTER,
    spacing: { before: 240, after: 240 },
    children: [
      new TextRun({
        text: "ABSTRACT",
        bold: true,
        size: 32,
        font: "Arial",
        color: "1B4F72"
      })
    ]
  }),

  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [CONTENT_WIDTH],
    rows: [
      hrow([
        new TableCell({
          borders: { top: headerBorder, bottom: headerBorder, left: headerBorder, right: headerBorder },
          shading: { fill: "EBF5FB", type: ShadingType.CLEAR },
          margins: { top: 160, bottom: 160, left: 200, right: 200 },
          width: { size: CONTENT_WIDTH, type: WidthType.DXA },

          children: [
            new Paragraph({
              alignment: AlignmentType.JUSTIFIED,
              spacing: { line: 360 },
              children: [
                new TextRun({
                  text: `Financial stress is a major challenge among college students, stemming from irregular income, untracked daily expenses, and poor savings habits. Survey data collected from 100 college students reveals that 72% do not track their expenses systematically, 65% experience significant financial stress, and only 30% maintain consistent savings. The root cause is not insufficient income but the absence of a consistent expense-tracking and financial literacy mechanism. This project, FinanceForStudent, adopts the design thinking methodology to systematically analyse the student financial behaviour ecosystem, identify friction points, and engineer a solution grounded in evidence. The proposed solution is a gamified financial literacy and tracking Android application that operates on the principle: "Track first. Save next. Then invest." The platform employs an RPG-style progression system with XP (Experience Points), HP (Health Points), and adaptive Zones to build sustainable financial habits while penalising poor financial behaviour. Expense tracking is automated through SMS interception, AI-powered natural language voice input, and manual entry. The backend, built on Django REST Framework with JWT authentication, computes adaptive savings targets aligned to the student's academic phase (Year 1–4), generating escalating save-rate goals from 10% to 25%. A 100-level financial literacy curriculum with interactive MCQ quizzes and scenario-based gate evaluations reinforces knowledge retention. The system achieves full core-feature implementation including authentication, home dashboard, streak calendars, XP/HP mechanics, admin panel, and AI stub integration. The expected impact includes measurable improvement in expense awareness, reduction in end-of-month financial shortfall, and development of disciplined money management habits among college students.`,
                  font: "Arial",
                  size: 20
                })
              ]
            })
          ]
        })
      ])
    ]
  }),

  pageBreak(),
];
// ─── TABLE OF CONTENTS ────────────────────────────────────────────────────────
const toc = [
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 240, after: 240 }, children: [new TextRun({ text: "TABLE OF CONTENTS", bold: true, size: 32, font: "Arial", color: "1B4F72" })] }),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [1440, 6480, 1440],
    rows: [
      hrow([cell("Chapter No.", "1B4F72", 1440, true), cell("Title", "1B4F72", 6480, true), cell("Page No.", "1B4F72", 1440, true, true)].map((c, i) => {
        const ws = [1440, 6480, 1440];
        const labels = ["Chapter No.", "Title", "Page No."];
        return new TableCell({ borders, width: { size: ws[i], type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ alignment: i === 2 ? AlignmentType.CENTER : AlignmentType.LEFT, children: [new TextRun({ text: labels[i], bold: true, font: "Arial", size: 20, color: "FFFFFF" })] })] });
      })),
      ...([
        ["", "Abstract", ""],
        ["", "List of Tables", ""],
        ["", "List of Figures", ""],
        ["1", "Introduction", ""],
        ["2", "Literature Review", ""],
        ["3", "Domain Area and System Context", ""],
        ["4", "Observation and Friction Analysis", ""],
        ["5", "Problem Structuring and Definition", ""],
        ["6", "Ideation and Concept Selection", ""],
        ["7", "Solution Blueprint", ""],
        ["8", "Implementation and Validation Plan", ""],
        ["9", "Expected Impact and Risk Assessment", ""],
        ["10", "Result and Conclusion", ""],
        ["11", "Future Work", ""],
        ["12", "Learning Outcomes of Design Thinking", ""],
        ["13", "Track Declaration and Publications", ""],
        ["14", "References", ""],
      ].map(([num, title, pg]) => hrow([cell(num, num ? "EBF5FB" : null, 1440, false, true), cell(title, num ? "EBF5FB" : null, 6480, !!num), cell(pg, num ? "EBF5FB" : null, 1440, false, true)])))
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 1: INTRODUCTION ──────────────────────────────────────────────────
const ch1 = [
  chapterHeader("1", "INTRODUCTION", "Course context, design thinking approach, and project overview"),
  blankLine(),
  heading2("1.1  Design Thinking as an Engineering Discipline"),
  para("Design thinking is a structured, human-centred problem-solving approach that demands deep contextual understanding before any solution is conceived. Unlike traditional engineering paradigms that begin with a specification, design thinking requires teams to observe real-world friction, structure complexity, precisely define the problem, then ideate and engineer. In this project, a problem-first methodology was applied to analyse the financial behaviour patterns of college students. Every stage produced a structured deliverable that progressed naturally into the next."),
  blankLine(),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [1440, 2880, 3240, 1800],
    rows: [
      hrow([1440, 2880, 3240, 1800].map((w, i) => new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: ["Stage", "Deliverable", "Purpose", "Chapter"][i], bold: true, font: "Arial", size: 20, color: "FFFFFF" })] })] }))),
      hrow([cell("Observe", "EBF5FB", 1440), cell("D1 — Understanding the Situation", "EBF5FB", 2880), cell("Identify friction points and gather evidence from student financial behaviour", "EBF5FB", 3240), cell("4", "EBF5FB", 1800, false, true)]),
      hrow([cell("Structure", null, 1440), cell("D2 — System Structuring (SCOPES)", null, 2880), cell("Organise observations into a structured system view using SCOPES framework", null, 3240), cell("5", null, 1800, false, true)]),
      hrow([cell("Define", "EBF5FB", 1440), cell("D3 — Problem Definition", "EBF5FB", 2880), cell("Formulate a precise, evidence-backed problem statement", "EBF5FB", 3240), cell("5", "EBF5FB", 1800, false, true)]),
      hrow([cell("Ideate", null, 1440), cell("D4 — Ideation", null, 2880), cell("Generate and compare multiple solution concepts systematically", null, 3240), cell("6", null, 1800, false, true)]),
      hrow([cell("Design", "EBF5FB", 1440), cell("D5 — Solution Blueprint", "EBF5FB", 2880), cell("Develop the selected idea into a full engineering solution", "EBF5FB", 3240), cell("7", "EBF5FB", 1800, false, true)]),
    ]
  }),
  blankLine(),
  heading2("1.2  Project Overview"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2880, 6480],
    rows: [
      hrow([cell("Project Title", "D5E8F0", 2880, true), cell("FinanceForStudent — Gamified Financial Literacy & Tracking Platform", "D5E8F0", 6480)]),
      hrow([cell("Domain", null, 2880, true), cell("Finance / AI Systems / Mobile Application Development", null, 6480)]),
      hrow([cell("System Being Studied", "D5E8F0", 2880, true), cell("Daily financial behaviour and expense management workflow of college students (Year 1–4)", "D5E8F0", 6480)]),
      hrow([cell("Problem Area", null, 2880, true), cell("Absence of consistent expense tracking and financial literacy mechanism among college students", null, 6480)]),
      hrow([cell("Core Principle", "D5E8F0", 2880, true), cell("Track first. Save next. Then invest.", "D5E8F0", 6480)]),
      hrow([cell("Track Declared at R1", null, 2880, true), cell("Product", null, 6480)]),
      hrow([cell("Technical Stack", "D5E8F0", 2880, true), cell("Android (Kotlin + Jetpack Compose) / Backend (Django REST Framework + SQLite3 + JWT + Gemini AI)", "D5E8F0", 6480)]),
      hrow([cell("Team", null, 2880, true), cell("Team 10", null, 6480)]),
    ]
  }),
  blankLine(),
  heading2("1.3  Structure of This Report"),
  para("This report documents the complete design thinking journey from initial student financial behaviour observation to production-ready solution implementation. Each chapter corresponds to a specific stage of the design thinking process (D1–D5) and builds systematically upon the findings of previous stages. All insights, friction points, and design decisions are fully traceable to original deliverables collected from 100 college students. The report progresses from evidence collection through system structuring, problem definition, idea comparison, and solution engineering, concluding with implementation status, impact analysis, and a reflection on the design thinking learning journey."),
  pageBreak(),
];

// ─── CHAPTER 2: LITERATURE REVIEW ─────────────────────────────────────────────
const ch2 = [
  chapterHeader("2", "LITERATURE REVIEW", "Domain research and design thinking methodology references"),
  blankLine(),
  heading2("2.1  Domain Literature"),
  para("The domain of student financial literacy and personal finance management has been studied extensively, revealing persistent behavioural gaps that technology-driven interventions can address."),
  blankLine(),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [540, 2160, 2520, 2520, 1620],
    rows: [
      hrow([[540, "Ref No."], [2160, "Authors & Year"], [2520, "Title (Abbreviated)"], [2520, "Key Finding"], [1620, "Gap It Leaves"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("[1]", "EBF5FB", 540), cell("Lusardi & Mitchell (2014)", "EBF5FB", 2160), cell("Economic Importance of Financial Literacy", "EBF5FB", 2520), cell("Low financial literacy directly correlates with poor savings behaviour and debt accumulation among youth", "EBF5FB", 2520), cell("Does not offer a tracking solution", "EBF5FB", 1620)]),
      hrow([cell("[2]", null, 540), cell("Deterding et al. (2011)", null, 2160), cell("Gamification: Using Game Design in Non-Game Contexts", null, 2520), cell("XP, levels, and streaks significantly improve engagement and habit formation in non-game applications", null, 2520), cell("Not applied to personal finance domain", null, 1620)]),
      hrow([cell("[3]", "EBF5FB", 540), cell("Worthy et al. (2010)", "EBF5FB", 2160), cell("College Student Financial Stress", "EBF5FB", 2520), cell("Financial stress in students leads to reduced academic performance and increased dropout risk", "EBF5FB", 2520), cell("No automated tracking solution proposed", "EBF5FB", 1620)]),
      hrow([cell("[4]", null, 540), cell("Hamari et al. (2014)", null, 2160), cell("Does Gamification Work? A Review", null, 2520), cell("Gamification produces positive effects on user motivation when rewards are relevant and progress is visible", null, 2520), cell("Requires domain-specific implementation design", null, 1620)]),
      hrow([cell("[5]", "EBF5FB", 540), cell("Copur-Gencturk et al. (2020)", "EBF5FB", 2160), cell("Effect of Financial Education on Saving Behaviour", "EBF5FB", 2520), cell("Structured financial education measurably improves saving rates among young adults", "EBF5FB", 2520), cell("Education alone without tracking tools is insufficient", "EBF5FB", 1620)]),
    ]
  }),
  blankLine(),
  heading2("2.2  Design Thinking Literature"),
  para("Design thinking literature emphasises observation before solutioning, structured iteration, and evidence-based decision-making. The D1–D5 framework used in this project maps directly to the Observe–Structure–Define–Ideate–Design model. Brown (2008) describes design thinking as inherently human-centred, requiring empathy with users before any solution can be meaningful. Liedtka (2018) demonstrates that structured design thinking consistently produces more innovative and adoptable outcomes than solutions developed from assumptions. This project strictly adheres to these principles by collecting real survey data from 100 students before defining any problem or ideating any solution."),
  blankLine(),
  heading2("2.3  Gap Statement"),
  boxedPara("Existing literature confirms that financial stress among students is widespread and persistent, and that gamification effectively improves engagement and habit formation. However, no existing solution combines automatic multi-modal expense tracking (SMS, voice, manual), an adaptive savings framework aligned to academic phase, and a gamified RPG learning curriculum into a single mobile-first platform targeted at college students. Most apps (e.g., Mint, Walnut) are built for salaried adults with stable incomes and do not account for the irregular, phase-dependent income patterns of students. This project addresses this compound gap by proposing FinanceForStudent — a platform designed from the ground up for the student financial context."),
  pageBreak(),
];

// ─── CHAPTER 3: DOMAIN AREA AND SYSTEM CONTEXT ───────────────────────────────
const ch3 = [
  chapterHeader("3", "DOMAIN AREA AND SYSTEM CONTEXT", "From D1 Section 1 — system boundary, stakeholders, and operating environment"),
  blankLine(),
  heading2("3.1  System Description"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2880, 6480],
    rows: [
      hrow([cell("Domain", "D5E8F0", 2880, true), cell("Finance / Personal Finance Management / AI-powered Mobile Systems", "D5E8F0", 6480)]),
      hrow([cell("System Being Studied", null, 2880, true), cell("The daily financial management workflow of college students in India — covering income receipt, spending decisions, savings behaviour, and financial awareness", null, 6480)]),
      hrow([cell("Primary Users", "D5E8F0", 2880, true), cell("College students (Year 1 to Year 4), aged 18–22", "D5E8F0", 6480)]),
      hrow([cell("Secondary Stakeholders", null, 2880, true), cell("Parents / allowance providers, educational institutions, future employers", null, 6480)]),
      hrow([cell("Operating Environment", "D5E8F0", 2880, true), cell("Daily student life — college campus, hostels, online transactions via UPI/bank apps, food delivery apps", "D5E8F0", 6480)]),
      hrow([cell("Current Scale", null, 2880, true), cell("100+ college students surveyed; platform targets all Year 1–4 students in Indian engineering colleges", null, 6480)]),
    ]
  }),
  blankLine(),
  heading2("3.2  Current System Workflow"),
  boxedPara("Income received (allowance / internship / freelance) → Stored in bank account or digital wallet → Daily unplanned spending on food, travel, entertainment, and shopping → No systematic expense tracking → End-of-month financial shortfall and financial stress\n\nActors: Students, Parents (income providers), Banks / UPI platforms\nCommon Delays / Inefficiencies: Lack of expense visibility, unplanned spending, no budgeting process, no financial education in curriculum"),
  blankLine(),
  heading2("3.3  System Boundary"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3120, 3120, 3120],
    rows: [
      hrow([[3120, "Included in Scope"], [3120, "Excluded from Scope"], [3120, "Reason for Exclusion"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 20, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Student income sources (allowance, internship, freelance)", "EBF5FB", 3120), cell("Professional financial planning", "EBF5FB", 3120), cell("Out of scope for student context", "EBF5FB", 3120)]),
      hrow([cell("Daily spending behaviour and expense tracking", null, 3120), cell("Investment portfolio management", null, 3120), cell("Requires financial market integration", null, 3120)]),
      hrow([cell("Budget awareness and savings targets", "EBF5FB", 3120), cell("Corporate or institutional financial systems", "EBF5FB", 3120), cell("Not relevant to student behaviour", "EBF5FB", 3120)]),
      hrow([cell("Financial literacy education (curriculum)", null, 3120), cell("Banking infrastructure changes", null, 3120), cell("Infrastructure decisions are bank-level", null, 3120)]),
      hrow([cell("SMS-based and voice-based expense capture", "EBF5FB", 3120), cell("Tax planning or investment returns", "EBF5FB", 3120), cell("Beyond student financial phase", "EBF5FB", 3120)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 4: OBSERVATION AND FRICTION ANALYSIS ─────────────────────────────
const ch4 = [
  chapterHeader("4", "OBSERVATION AND FRICTION ANALYSIS", "From D1 — evidence collection, observations, and friction identification (Empathize Stage)"),
  blankLine(),
  heading2("4.1  Evidence Collection"),
  para("Evidence was collected through a structured survey conducted among 100 college students across all four academic years and multiple financial phases (dependent, internship, freelancing, placement). The survey captured income sources, spending patterns, expense tracking behaviours, financial stress levels, savings habits, and willingness to adopt digital tools. Participants included students managing allowances only, students with internship stipends, and students with part-time freelancing income, providing a comprehensive view of the student financial lifecycle."),
  blankLine(),
  heading2("4.2  Key Observations"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [720, 3600, 2880, 2160],
    rows: [
      hrow([[720, "Obs. ID"], [3600, "Observation"], [2880, "Evidence Source"], [2160, "Strength"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("O1", "EBF5FB", 720), cell("72% of students do not systematically track daily expenses", "EBF5FB", 3600), cell("Student survey (100 respondents)", "EBF5FB", 2880), cell("High — direct survey data", "EBF5FB", 2160)]),
      hrow([cell("O2", null, 720), cell("Income sources are irregular — allowances, internship stipends, and freelance earnings vary month to month", null, 3600), cell("Student financial behaviour interviews", null, 2880), cell("High — multi-phase evidence", null, 2160)]),
      hrow([cell("O3", "EBF5FB", 720), cell("Social pressure leads to impulsive spending on dining, entertainment, and lifestyle upgrades", "EBF5FB", 3600), cell("Peer influence observation and survey", "EBF5FB", 2880), cell("Medium — self-reported", "EBF5FB", 2160)]),
      hrow([cell("O4", null, 720), cell("Financial education is absent from most college curricula, leaving students without budgeting knowledge", null, 3600), cell("Curriculum review and student feedback", null, 2880), cell("High — curriculum gap confirmed", null, 2160)]),
      hrow([cell("O5", "EBF5FB", 720), cell("65% experience significant financial stress; 48% run out of money before month-end", "EBF5FB", 3600), cell("Student survey (100 respondents)", "EBF5FB", 2880), cell("High — quantified survey data", "EBF5FB", 2160)]),
      hrow([cell("O6", null, 720), cell("Only 30% of students maintain any consistent savings from their income", null, 3600), cell("Student survey (100 respondents)", null, 2880), cell("High — survey-validated", null, 2160)]),
    ]
  }),
  blankLine(),
  heading2("4.3  Friction Points (Critical Section)"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [720, 4320, 2160, 2160],
    rows: [
      hrow([[720, "ID"], [4320, "Friction Statement"], [2160, "Source Observations"], [2160, "Stakeholder Affected"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("F1", "EBF5FB", 720), cell("The absence of a structured expense tracking mechanism causes students to remain unaware of their spending patterns, resulting in unplanned end-of-month shortfalls", "EBF5FB", 4320), cell("O1, O5", "EBF5FB", 2160), cell("Students", "EBF5FB", 2160)]),
      hrow([cell("F2", null, 720), cell("Irregular and multi-source income makes consistent budgeting difficult, preventing students from establishing saving targets aligned to their actual cash flow", null, 4320), cell("O2", null, 2160), cell("Students", null, 2160)]),
      hrow([cell("F3", "EBF5FB", 720), cell("Social and peer pressure drives impulsive spending, overriding any informal financial intentions students may have", "EBF5FB", 4320), cell("O3", "EBF5FB", 2160), cell("Students", "EBF5FB", 2160)]),
      hrow([cell("F4", null, 720), cell("The absence of financial literacy education in the college curriculum prevents students from understanding budgeting and expense management fundamentals", null, 4320), cell("O4", null, 2160), cell("Students, Institutions", null, 2160)]),
      hrow([cell("F5", "EBF5FB", 720), cell("Students realise overspending only after money runs out, making financial correction reactive rather than proactive", "EBF5FB", 4320), cell("O5", "EBF5FB", 2160), cell("Students", "EBF5FB", 2160)]),
    ]
  }),
  blankLine(),
  heading2("4.4  Stakeholder Impact Summary"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2340, 2340, 2340, 2340],
    rows: [
      hrow([[2340, "Stakeholder"], [2340, "Primary Impact"], [2340, "Secondary Impact"], [2340, "Evidence"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Students", "EBF5FB", 2340), cell("Financial stress affecting mental well-being and academic concentration", "EBF5FB", 2340), cell("Reduced focus on studies; increased financial dependency", "EBF5FB", 2340), cell("O5, Survey", "EBF5FB", 2340)]),
      hrow([cell("Parents", null, 2340), cell("Increased allowance requests due to poor student financial management", null, 2340), cell("Financial burden on family; dependency persists beyond college", null, 2340), cell("O2, Interviews", null, 2340)]),
      hrow([cell("Educational Institutions", "EBF5FB", 2340), cell("Student financial stress indirectly reduces academic performance metrics", "EBF5FB", 2340), cell("Reputational and welfare concerns", "EBF5FB", 2340), cell("O4, O5", "EBF5FB", 2340)]),
      hrow([cell("Future Employers / Society", null, 2340), cell("Poor financial habits formed in college persist into professional life", null, 2340), cell("Lower employee productivity and financial stability", null, 2340), cell("Behavioural research", null, 2340)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 5: PROBLEM STRUCTURING AND DEFINITION ────────────────────────────
const ch5 = [
  chapterHeader("5", "PROBLEM STRUCTURING AND DEFINITION", "From D2 (SCOPES) and D3 — focus selection and precise problem statement (Define Stage)"),
  blankLine(),
  heading2("5.1  System Structuring — SCOPES Analysis (From D2)"),
  para("The SCOPES framework organises D1 observations into a structured system view before problem definition. Each element draws exclusively from D1 survey evidence."),
  blankLine(),
  new Paragraph({ spacing: { before: 120, after: 60 }, children: [new TextRun({ text: "S — Situation", bold: true, font: "Arial", size: 22, color: "1B4F72" })] }),
  boxedPara("College students in India receive income through highly irregular channels — parental allowances, internship stipends, and freelance or part-time work. This income is then spent reactively across food, transport, entertainment, and shopping with no structured tracking. The majority of students (72%) operate without any expense recording mechanism. This creates a compounding problem: without visibility into spending, students cannot identify patterns, cannot set meaningful savings targets, and cannot build financial discipline. The situation is further complicated by the four-phase financial journey of students — from fully dependent in Year 1 to placement-ready in Year 4 — each phase having distinct income levels and expense pressures."),
  blankLine(),
  new Paragraph({ spacing: { before: 80, after: 60 }, children: [new TextRun({ text: "C — Constraints", bold: true, font: "Arial", size: 22, color: "1B4F72" })] }),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3120, 1560, 4680],
    rows: [
      hrow([[3120, "Constraint"], [1560, "Type"], [4680, "Evidence from D1"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "2E86C1", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Students have limited time for complex financial tools", null, 3120), cell("Time", null, 1560), cell("O1 — students skip tracking due to effort", null, 4680)]),
      hrow([cell("Varying levels of financial knowledge across year groups", "EBF5FB", 3120), cell("Human", "EBF5FB", 1560), cell("O4 — no financial education in curriculum", "EBF5FB", 4680)]),
      hrow([cell("Irregular income makes fixed-budget approaches impractical", null, 3120), cell("Financial", null, 1560), cell("O2 — multiple variable income sources", null, 4680)]),
      hrow([cell("Peer influence overrides individual financial intent", "EBF5FB", 3120), cell("Social", "EBF5FB", 1560), cell("O3 — social pressure drives impulsive spending", "EBF5FB", 4680)]),
    ]
  }),
  blankLine(),
  new Paragraph({ spacing: { before: 80, after: 60 }, children: [new TextRun({ text: "O — Observed Pain Points", bold: true, font: "Arial", size: 22, color: "1B4F72" })] }),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3120, 1560, 1560, 3120],
    rows: [
      hrow([[3120, "Pain Point"], [1560, "Severity"], [1560, "Frequency"], [3120, "Evidence"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "2E86C1", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("No expense tracking (72% of students)", null, 3120), cell("Critical", null, 1560), cell("Daily", null, 1560), cell("O1, Survey", null, 3120)]),
      hrow([cell("Financial stress and end-of-month shortfall", "EBF5FB", 3120), cell("High", "EBF5FB", 1560), cell("Monthly", "EBF5FB", 1560), cell("O5, Survey (65%, 48%)", "EBF5FB", 3120)]),
      hrow([cell("Absence of budgeting knowledge", null, 3120), cell("High", null, 1560), cell("Persistent", null, 1560), cell("O4", null, 3120)]),
      hrow([cell("Impulsive peer-driven spending", "EBF5FB", 3120), cell("Medium", "EBF5FB", 1560), cell("Weekly", "EBF5FB", 1560), cell("O3", "EBF5FB", 3120)]),
    ]
  }),
  blankLine(),
  new Paragraph({ spacing: { before: 80, after: 60 }, children: [new TextRun({ text: "P — Prioritisation and Focus Selection", bold: true, font: "Arial", size: 22, color: "1B4F72" })] }),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2880, 2880, 1440, 2160],
    rows: [
      hrow([[2880, "Candidate Focus Area"], [2880, "Why Considered"], [1440, "Selected?"], [2160, "Reason"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "2E86C1", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Consistent expense tracking failure", null, 2880), cell("Affects 72% of students; root of all downstream friction", null, 2880), cell("YES", null, 1440), cell("Highest impact + highest frequency + directly actionable", null, 2160)]),
      hrow([cell("Irregular income management", "EBF5FB", 2880), cell("Complicates budgeting but is secondary to tracking", "EBF5FB", 2880), cell("Partial", "EBF5FB", 1440), cell("Addressed via adaptive savings targets in solution", "EBF5FB", 2160)]),
      hrow([cell("Social peer pressure spending", null, 2880), cell("Significant driver of overspending", null, 2880), cell("No", null, 1440), cell("Behavioural; indirectly addressed through XP/HP penalties", null, 2160)]),
    ]
  }),
  blankLine(),
  heading2("5.2  Detailed Current Workflow (From D3)"),
  boxedPara("Income received → Money stored in bank / digital wallet → Daily unplanned spending on food, travel, entertainment, and shopping → [FRICTION POINT: No expense tracking] → [FRICTION POINT: No budget awareness] → End-of-month financial shortfall and financial stress\n\nStudents discover overspending only when their balance is exhausted. Correction is reactive, not proactive. There is no mechanism to catch overspending trends early, no financial education to build awareness, and no habit-forming system to incentivise consistent behaviour."),
  blankLine(),
  heading2("5.3  Friction Points Carried Forward"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [720, 5040, 3600],
    rows: [
      hrow([[720, "ID"], [5040, "Friction Statement"], [3600, "Why Prioritised"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("F1", "EBF5FB", 720), cell("No structured expense tracking → spending invisibility and end-of-month shortfall", "EBF5FB", 5040), cell("Affects 72% of surveyed students; direct cause of financial stress", "EBF5FB", 3600)]),
      hrow([cell("F4", null, 720), cell("No financial literacy in curriculum → students lack fundamental budgeting knowledge", null, 5040), cell("Root cause of behavioural gap; structural problem requiring educational intervention", null, 3600)]),
      hrow([cell("F5", "EBF5FB", 720), cell("Reactive financial correction → students cannot prevent overspending, only respond to it", "EBF5FB", 5040), cell("Prevents habit formation; requires proactive nudging system", "EBF5FB", 3600)]),
    ]
  }),
  blankLine(),
  heading2("5.4  Problem Statement"),
  boxedPara("The absence of a structured and consistent expense tracking and budgeting mechanism for students with irregular income limits their ability to gain timely visibility into daily spending patterns. Without a systematic way to monitor and categorise expenses, financial decisions become reactive rather than planned. This lack of clarity prevents efficient allocation of limited financial resources across essential and non-essential needs. As a result, students are unable to identify overspending trends early or adjust their behaviour accordingly. The gap in proactive financial awareness restricts the development of disciplined and sustainable money management practices."),
  blankLine(),
  heading2("5.5  Problem Boundary"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3120, 3120, 3120],
    rows: [
      hrow([[3120, "Included"], [3120, "Excluded"], [3120, "Reason"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Student income sources (all types)", "EBF5FB", 3120), cell("Professional financial planning", "EBF5FB", 3120), cell("Beyond student financial phase", "EBF5FB", 3120)]),
      hrow([cell("Daily expense tracking and categorisation", null, 3120), cell("Investment portfolio management", null, 3120), cell("Requires market integration", null, 3120)]),
      hrow([cell("Budget awareness and savings habit formation", "EBF5FB", 3120), cell("Corporate or banking infrastructure", "EBF5FB", 3120), cell("Not relevant to student scope", "EBF5FB", 3120)]),
      hrow([cell("Financial literacy education via app curriculum", null, 3120), cell("Tax planning or insurance", null, 3120), cell("Beyond student needs at this stage", null, 3120)]),
    ]
  }),
  blankLine(),
  heading2("5.6  Decision Problem"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3120, 1560, 1560, 3120],
    rows: [
      hrow([[3120, "Decision"], [1560, "Decision-Maker"], [1560, "Frequency"], [3120, "Difficulty"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("How much money to allocate for daily expenses", "EBF5FB", 3120), cell("Students", "EBF5FB", 1560), cell("Daily", "EBF5FB", 1560), cell("No visibility into spending history", "EBF5FB", 3120)]),
      hrow([cell("How to categorise spending for budgeting", null, 3120), cell("Students", null, 1560), cell("Weekly", null, 1560), cell("No categorisation system or guidance", null, 3120)]),
      hrow([cell("When to reduce or control spending", "EBF5FB", 3120), cell("Students", "EBF5FB", 1560), cell("Monthly", "EBF5FB", 1560), cell("Discovered only after money runs out", "EBF5FB", 3120)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 6: IDEATION AND CONCEPT SELECTION ────────────────────────────────
const ch6 = [
  chapterHeader("6", "IDEATION AND CONCEPT SELECTION", "From D4 — systematic idea generation, comparison, and selection (Ideation Stage)"),
  blankLine(),
  heading2("6.1  Ideation Schema Selected"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3120, 2160, 1560, 2520],
    rows: [
      hrow([[3120, "Schema"], [2160, "Use When"], [1560, "Selected?"], [2520, "Justification"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Prevent → Detect → Respond → Improve", "EBF5FB", 3120), cell("Behavioural and process-based problems", "EBF5FB", 2160), cell("YES", "EBF5FB", 1560), cell("The problem is behavioural. Students need a system that prevents overspending, detects patterns, responds with feedback and nudges, and improves habits over time", "EBF5FB", 2520)]),
    ]
  }),
  blankLine(),
  heading2("6.2  Ideas Generated"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [720, 2880, 1440, 4320],
    rows: [
      hrow([[720, "ID"], [2880, "Idea Name"], [1440, "Intervention Point"], [4320, "Mechanism Description"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("I1", "EBF5FB", 720), cell("Manual Budget Reminder System", "EBF5FB", 2880), cell("Prevent", "EBF5FB", 1440), cell("Sends scheduled reminders prompting students to manually record expenses and review remaining budget. Low automation, high dependency on user discipline.", "EBF5FB", 4320)]),
      hrow([cell("I2", null, 720), cell("Expense Pattern Detection Engine", null, 2880), cell("Detect", null, 1440), cell("Uses AI to analyse transaction history and identify unusual or risky spending behaviour. Provides insights but does not actively guide or change behaviour.", null, 4320)]),
      hrow([cell("I3", "EBF5FB", 720), cell("Gamified Financial Management System with Automatic Expense and Credit Tracking", "EBF5FB", 2880), cell("Prevent / Detect / Respond / Improve", "EBF5FB", 1440), cell("Combines automatic expense tracking via SMS, voice AI, and manual entry with a gamification system (XP, HP, Zones, levels) that rewards responsible financial behaviour and savings habits. Includes financial literacy curriculum and adaptive targets.", "EBF5FB", 4320)]),
      hrow([cell("I4", null, 720), cell("Automatic Expense Tracking System (SMS and Voice only)", null, 2880), cell("Prevent / Detect", null, 1440), cell("Automatically reads bank SMS messages and voice input to record expenses without manual entry. Strong automation but no behaviour engagement, no education, no gamification.", null, 4320)]),
    ]
  }),
  blankLine(),
  heading2("6.3  Idea Comparison"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [720, 1440, 1800, 1440, 3960],
    rows: [
      hrow([[720, "Idea ID"], [1440, "Feasibility"], [1800, "Completeness"], [1440, "Originality"], [3960, "Notes"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("I1", "EBF5FB", 720), cell("H", "EBF5FB", 1440), cell("M", "EBF5FB", 1800), cell("L", "EBF5FB", 1440), cell("Easy to implement but relies entirely on user discipline; does not automate or educate", "EBF5FB", 3960)]),
      hrow([cell("I2", null, 720), cell("M", null, 1440), cell("H", null, 1800), cell("M", null, 1440), cell("Provides insights but requires historical data; does not actively prevent or change behaviour", null, 3960)]),
      hrow([cell("I3", "EBF5FB", 720), cell("M", "EBF5FB", 1440), cell("H", "EBF5FB", 1800), cell("H", "EBF5FB", 1440), cell("Comprehensive — combines automation, reminders, gamification, and education. Complexity is higher but justified by completeness", "EBF5FB", 3960)]),
      hrow([cell("I4", null, 720), cell("H", null, 1440), cell("H", null, 1800), cell("H", null, 1440), cell("Strong tracking automation but no habit-building, no financial literacy, no long-term engagement mechanism", null, 3960)]),
    ]
  }),
  blankLine(),
  heading2("6.4  Selected Idea and Justification"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2880, 6480],
    rows: [
      hrow([cell("Selected Idea ID and Name", "D5E8F0", 2880, true), cell("I3 — Gamified Financial Management System with Automatic Expense and Credit Tracking", "D5E8F0", 6480)]),
      hrow([cell("Why This Idea Was Selected", null, 2880, true), cell("I3 is the only idea that addresses all three root friction points: tracking (F1), financial literacy (F4), and reactive behaviour (F5). It achieves High Completeness and High Originality while combining automation, gamification, and education into a single cohesive system. I4 achieves similar automation but lacks the behavioural engagement layer. I1 and I2 address only one dimension of the problem.", null, 6480)]),
      hrow([cell("Why Other Ideas Were Not Selected", "D5E8F0", 2880, true), cell("I1: Requires manual effort and depends on user discipline — does not solve the core tracking problem. I2: Detects spending issues but does not actively guide behaviour or educate. I4: Automates tracking but does not motivate users or build financial knowledge.", "D5E8F0", 6480)]),
      hrow([cell("Key Trade-offs Acknowledged", null, 2880, true), cell("System complexity is higher than alternatives. Requires reliable SMS parsing, push notification infrastructure, and an engaging gamification design. The Gemini AI layer adds sophistication that requires API key integration.", null, 6480)]),
      hrow([cell("Connection to D3 Problem", "D5E8F0", 2880, true), cell("I3 directly addresses the D3 problem by ensuring expenses are automatically tracked while encouraging consistent financial discipline through reminders, rewards, adaptive savings targets, and a financial literacy curriculum.", "D5E8F0", 6480)]),
    ]
  }),
  blankLine(),
  heading2("6.5  Value Proposition Statement"),
  boxedPara("For college students who experience financial stress, untracked spending, and limited money management knowledge, FinanceForStudent provides a gamified financial literacy and tracking platform that automatically records expenses via SMS and voice, delivers phase-adaptive savings targets, and builds financial discipline through an engaging RPG progression system — unlike generic budgeting apps that are built for adults, FinanceForStudent is designed from the ground up for the irregular, phase-dependent financial reality of college students."),
  blankLine(),
  heading2("6.6  Assumptions and Risks at Ideation Stage"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2340, 2340, 2340, 2340],
    rows: [
      hrow([[2340, "Assumption"], [2340, "Why It Matters"], [2340, "Risk If Wrong"], [2340, "How to Validate"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Students allow SMS read permission", "EBF5FB", 2340), cell("Required for automatic transaction capture without manual entry", "EBF5FB", 2340), cell("SMS tracking feature becomes unavailable; only manual entry works", "EBF5FB", 2340), cell("User testing with Android permissions UX", "EBF5FB", 2340)]),
      hrow([cell("Gemini AI correctly parses bank SMS messages", null, 2340), cell("Ensures accurate expense data without manual correction", null, 2340), cell("Incorrect transaction records undermine trust in the system", null, 2340), cell("Testing with sample SMS data from major Indian banks", null, 2340)]),
      hrow([cell("Students find gamification engaging over time", "EBF5FB", 2340), cell("Engagement drives streak maintenance and habit formation", "EBF5FB", 2340), cell("Low retention after initial novelty wears off", "EBF5FB", 2340), cell("Longitudinal user testing and streak analytics", "EBF5FB", 2340)]),
      hrow([cell("Students use smartphones regularly throughout the day", null, 2340), cell("Needed for timely expense logging and notifications", null, 2340), cell("Low engagement due to infrequent app access", null, 2340), cell("Student survey on smartphone usage patterns", null, 2340)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 7: SOLUTION BLUEPRINT ────────────────────────────────────────────
const ch7 = [
  chapterHeader("7", "SOLUTION BLUEPRINT", "From D5 — mechanism, architecture, data requirements, and stakeholder roles"),
  blankLine(),
  heading2("7.1  Solution Description"),
  boxedPara("FinanceForStudent is a gamified financial literacy and tracking Android application designed specifically for college students (Year 1 to Year 4). It operates on the core principle: \"Track first. Save next. Then invest.\" The platform removes the primary barrier to financial discipline — the effort required to track spending — by automating expense capture through three channels: (1) SMS Auto-Read via Android BroadcastReceiver that intercepts bank transaction SMS messages, extracts structured data using the Gemini AI API, and presents it for user confirmation; (2) Voice/Text AI Input where students speak or type natural language descriptions (e.g., \"spent 150 on food\") that are parsed by the AI layer into categorised transactions; and (3) Manual Entry for cash or untracked expenses via a quick-entry form.\n\nOnce spending is tracked, the system drives financial education through a 100-level RPG curriculum divided into four Zone progressions (Rose → Gold → Teal → Plum). Each level includes financial literacy lessons and interactive MCQ quizzes. Adaptive savings targets are computed by the backend based on the student's academic phase — 10% in Year 1, rising to 25% in Year 4. The XP/HP game system rewards positive behaviours (logging expenses, completing lessons, maintaining streaks) and penalises negative ones (missed logs, overbudgeting, broken streaks), creating a sustainable feedback loop that builds financial discipline without requiring external motivation."),
  blankLine(),
  heading2("7.2  Solution Architecture"),
  new Paragraph({ spacing: { before: 120, after: 60 }, children: [new TextRun({ text: "7.2a — Component Table", bold: true, font: "Arial", size: 20 })] }),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2160, 2160, 1440, 1800, 1800],
    rows: [
      hrow([[2160, "Component"], [2160, "Function"], [1440, "Technology"], [1800, "Inputs"], [1800, "Outputs"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Android Frontend", "EBF5FB", 2160), cell("User interface, expense entry, dashboard, level map, quizzes", "EBF5FB", 2160), cell("Kotlin + Jetpack Compose", "EBF5FB", 1440), cell("User actions, SMS intercepts", "EBF5FB", 1800), cell("UI state, API requests", "EBF5FB", 1800)]),
      hrow([cell("Django REST Backend", null, 2160), cell("Business logic, stats computation, adaptive targets, game mechanics", null, 2160), cell("Django + DRF + SQLite3", null, 1440), cell("API calls from frontend", null, 1800), cell("JSON responses, game state", null, 1800)]),
      hrow([cell("JWT Authentication", "EBF5FB", 2160), cell("Stateless secure user sessions — register, login, auto-login", "EBF5FB", 2160), cell("SimpleJWT", "EBF5FB", 1440), cell("Credentials", "EBF5FB", 1800), cell("Access / Refresh tokens", "EBF5FB", 1800)]),
      hrow([cell("SMS BroadcastReceiver", null, 2160), cell("Intercepts bank SMS messages for automatic transaction detection", null, 2160), cell("Android BroadcastReceiver", null, 1440), cell("Incoming SMS", null, 1800), cell("Raw SMS text to AI layer", null, 1800)]),
      hrow([cell("Gemini AI Integration", "EBF5FB", 2160), cell("Parses SMS and voice/text input into structured expense data", "EBF5FB", 2160), cell("Google Gemini API (stub active)", "EBF5FB", 1440), cell("Raw SMS / voice text", "EBF5FB", 1800), cell("Structured transaction JSON", "EBF5FB", 1800)]),
      hrow([cell("XP / HP Game Engine", null, 2160), cell("Awards XP for positive actions; deducts HP for negative behaviour; drives level-ups", null, 2160), cell("Django services.py", null, 1440), cell("User actions, cron triggers", null, 1800), cell("XPLog, HPLog, level state", null, 1800)]),
      hrow([cell("Level & Curriculum System", "EBF5FB", 2160), cell("100-level seeded curriculum with lessons, MCQ quizzes, and gate evaluations", "EBF5FB", 2160), cell("Django + Jazzmin Admin", "EBF5FB", 1440), cell("User progress data", "EBF5FB", 1800), cell("Unlocked levels, XP awards", "EBF5FB", 1800)]),
      hrow([cell("Streak & Adaptive Targets", null, 2160), cell("Tracks daily consistency; computes phase-based savings rate targets", null, 2160), cell("Django backend logic", null, 1440), cell("User phase, income data", null, 1800), cell("Streak status, save targets", null, 1800)]),
    ]
  }),
  blankLine(),
  new Paragraph({ spacing: { before: 120, after: 60 }, children: [new TextRun({ text: "7.2b — Architecture Diagram", bold: true, font: "Arial", size: 20 })] }),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [CONTENT_WIDTH],
    rows: [hrow([new TableCell({
      borders: { top: headerBorder, bottom: headerBorder, left: headerBorder, right: headerBorder },
      shading: { fill: "F2F3F4", type: ShadingType.CLEAR },
      margins: { top: 160, bottom: 160, left: 200, right: 200 },
      width: { size: CONTENT_WIDTH, type: WidthType.DXA },
      children: [
        new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "[ Android App — Kotlin + Jetpack Compose ]", bold: true, font: "Courier New", size: 20 })] }),
        new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "SMS BroadcastReceiver  |  Voice/Text Input  |  Manual Entry Form", font: "Courier New", size: 18 })] }),
        new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "↓ Retrofit2 + OkHttp REST API calls ↓", font: "Courier New", size: 18 })] }),
        new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "[ Django REST Framework Backend ]", bold: true, font: "Courier New", size: 20 })] }),
        new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "JWT Auth  |  Expense Tracking  |  XP/HP Engine  |  Adaptive Targets", font: "Courier New", size: 18 })] }),
        new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "Level Curriculum  |  Streak System  |  Jazzmin Admin Panel", font: "Courier New", size: 18 })] }),
        new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "↓              ↓              ↓", font: "Courier New", size: 18 })] }),
        new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "[ SQLite3 DB ]    [ Gemini AI API ]    [ Firebase (Push — planned) ]", font: "Courier New", size: 18 })] }),
      ]
    })])]
  }),
  blankLine(),
  heading2("7.3  Game System Mechanics"),
  new Paragraph({ spacing: { before: 80, after: 60 }, children: [new TextRun({ text: "XP System (Rewards)", bold: true, font: "Arial", size: 20, color: "1B4F72" })] }),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3600, 1800, 3960],
    rows: [
      hrow([[3600, "Action"], [1800, "XP Awarded"], [3960, "Rationale"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "27AE60", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("SMS auto-transaction confirmed by user", "E9F7EF", 3600), cell("+80 XP", "E9F7EF", 1800), cell("Rewards automation adoption and confirmation habit", "E9F7EF", 3960)]),
      hrow([cell("Voice/Text AI expense logging", null, 3600), cell("+60 XP", null, 1800), cell("Rewards natural language expense reporting", null, 3960)]),
      hrow([cell("Manual expense entry", "E9F7EF", 3600), cell("+40 XP", "E9F7EF", 1800), cell("Incentivises effort when automation is unavailable", "E9F7EF", 3960)]),
      hrow([cell("Financial literacy lesson completed", null, 3600), cell("+80 XP", null, 1800), cell("Rewards knowledge acquisition", null, 3960)]),
      hrow([cell("Perfect MCQ quiz score", "E9F7EF", 3600), cell("+120 XP", "E9F7EF", 1800), cell("Highest reward for demonstrated learning", "E9F7EF", 3960)]),
    ]
  }),
  blankLine(),
  new Paragraph({ spacing: { before: 80, after: 60 }, children: [new TextRun({ text: "HP System (Penalties)", bold: true, font: "Arial", size: 20, color: "C0392B" })] }),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3600, 1800, 3960],
    rows: [
      hrow([[3600, "Negative Behaviour"], [1800, "HP Penalty"], [3960, "Rationale"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "C0392B", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Missed daily expense log", "FDEDEC", 3600), cell("-10 HP", "FDEDEC", 1800), cell("Penalises inconsistency in tracking habit", "FDEDEC", 3960)]),
      hrow([cell("Overbudgeting in a category", null, 3600), cell("-15 HP", null, 1800), cell("Penalises exceeding set budget limits", null, 3960)]),
      hrow([cell("Breaking a daily streak", "FDEDEC", 3600), cell("-20 HP", "FDEDEC", 1800), cell("Highest penalty to protect streak habit formation", "FDEDEC", 3960)]),
    ]
  }),
  blankLine(),
  new Paragraph({ spacing: { before: 80, after: 60 }, children: [new TextRun({ text: "Zone Progression System", bold: true, font: "Arial", size: 20, color: "1B4F72" })] }),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [1440, 2160, 2880, 3080],
    rows: [
      hrow([[1440, "Zone"], [2160, "Year / Phase"], [2880, "Save Rate Target"], [3080, "Unlock Condition"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("🌹 Rose", "FDEDEC", 1440), cell("Year 1 — Dependent", "FDEDEC", 2160), cell("10% save rate", "FDEDEC", 2880), cell("Default starting zone", "FDEDEC", 3080)]),
      hrow([cell("🌟 Gold", "FEF9E7", 1440), cell("Year 2 — Internship", "FEF9E7", 2160), cell("15% save rate", "FEF9E7", 2880), cell("Rose zone completed + savings target met", "FEF9E7", 3080)]),
      hrow([cell("🌊 Teal", "EBF5FB", 1440), cell("Year 3 — Freelancing", "EBF5FB", 2160), cell("20% save rate (rolling 3-month avg)", "EBF5FB", 2880), cell("Gold zone completed + 3-month avg savings", "EBF5FB", 3080)]),
      hrow([cell("🍇 Plum", "F4ECF7", 1440), cell("Year 4 — Placement / Final Year", "F4ECF7", 2160), cell("25% save rate", "F4ECF7", 2880), cell("Teal zone completed + streak conditions", "F4ECF7", 3080)]),
    ]
  }),
  blankLine(),
  heading2("7.4  Data Requirements"),
  new Paragraph({ spacing: { before: 80, after: 60 }, children: [new TextRun({ text: "7.4a — Database Overview", bold: true, font: "Arial", size: 20 })] }),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2160, 3600, 3600],
    rows: [
      hrow([[2160, "Model / Table"], [3600, "Fields / Data Stored"], [3600, "Purpose"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("User", "EBF5FB", 2160), cell("XP, HP, Level, Zone, academic phase, adaptive targets, streak data", "EBF5FB", 3600), cell("Core RPG stats and adaptive financial targets per student", "EBF5FB", 3600)]),
      hrow([cell("Transaction", null, 2160), cell("Amount, category, source (SMS/voice/manual), timestamp, confirmed status", null, 3600), cell("Master ledger for all money movements", null, 3600)]),
      hrow([cell("Level & LevelProgress", "EBF5FB", 2160), cell("Level number, zone, lesson content, quiz questions, completion status per user", "EBF5FB", 3600), cell("100-level financial literacy curriculum with per-user progress tracking", "EBF5FB", 3600)]),
      hrow([cell("XPLog & HPLog", null, 2160), cell("Event type, delta value, timestamp, trigger action", null, 3600), cell("Full audit trail of all gamified events for transparency and analytics", null, 3600)]),
      hrow([cell("Streak", "EBF5FB", 2160), cell("Current streak count, last active date, freeze available, freeze used", "EBF5FB", 3600), cell("Tracks daily consistency and Streak Freeze availability", "EBF5FB", 3600)]),
    ]
  }),
  blankLine(),
  heading2("7.5  Stakeholder Roles in the Solution"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2340, 2340, 2340, 2340],
    rows: [
      hrow([[2340, "Stakeholder"], [2340, "Role in the Solution"], [2340, "What Changes vs Current System"], [2340, "Frequency"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Students", "EBF5FB", 2340), cell("Primary users — track expenses, complete levels, maintain streaks, review savings targets", "EBF5FB", 2340), cell("Expenses tracked automatically; education embedded in daily app interaction; savings targets become visible", "EBF5FB", 2340), cell("Daily", "EBF5FB", 2340)]),
      hrow([cell("System (Backend)", null, 2340), cell("Automatically computes XP/HP changes, detects streak breaks, calculates adaptive targets, serves curriculum", null, 2340), cell("Replaces manual financial tracking with automated, intelligent computation", null, 2340), cell("Continuous", null, 2340)]),
      hrow([cell("Admin / Faculty", "EBF5FB", 2340), cell("Manage curriculum content via Jazzmin admin panel; monitor student financial health aggregates", "EBF5FB", 2340), cell("Replaces no oversight with structured admin interface for curriculum management", "EBF5FB", 2340), cell("Weekly / as needed", "EBF5FB", 2340)]),
      hrow([cell("Parents", null, 2340), cell("Indirect beneficiaries — students reduce requests for extra money as savings improve", null, 2340), cell("Reduced financial dependency from students", null, 2340), cell("Indirect", null, 2340)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 8: IMPLEMENTATION AND VALIDATION PLAN ────────────────────────────
const ch8 = [
  chapterHeader("8", "IMPLEMENTATION AND VALIDATION PLAN", "From D5 Section 6 — phased development and prototype or pilot activity"),
  blankLine(),
  heading2("8.1  Implementation Phases"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [1440, 2160, 2880, 2160, 720],
    rows: [
      hrow([[1440, "Phase"], [2160, "Goal"], [2880, "Key Activities"], [2160, "Output / Milestone"], [720, "Status"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Phase 1", "EBF5FB", 1440), cell("Core authentication and home dashboard", "EBF5FB", 2160), cell("JWT Register/Login/Auto-Login, Home dashboard with dynamic stats, streak calendar, XP/HP status", "EBF5FB", 2880), cell("Functional auth flow + dashboard", "EBF5FB", 2160), cell("✅", "EBF5FB", 720)]),
      hrow([cell("Phase 2", null, 1440), cell("Expense tracking system", null, 2160), cell("Manual expense entry form, SMS BroadcastReceiver integration, transaction confirmation flow", null, 2880), cell("Full expense tracking with XP awards", null, 2160), cell("✅", null, 720)]),
      hrow([cell("Phase 3", "EBF5FB", 1440), cell("Level system and curriculum", "EBF5FB", 2160), cell("100-level seeding via seed_levels command, Zone grouping, lesson content, MCQ quiz system with XP awards", "EBF5FB", 2880), cell("Full gamified level map with curriculum", "EBF5FB", 2160), cell("✅", "EBF5FB", 720)]),
      hrow([cell("Phase 4", null, 1440), cell("Admin panel and HP damage logic", null, 2160), cell("Jazzmin admin dashboard, HP damage implementation in services.py, XPLog and HPLog audit trail", null, 2880), cell("Complete game mechanics backend", null, 2160), cell("✅", null, 720)]),
      hrow([cell("Phase 5", "EBF5FB", 1440), cell("AI layer integration", "EBF5FB", 2160), cell("Replace Gemini AI stubs with live API calls, voice/text NLP parsing, LLM-based gate evaluations", "EBF5FB", 2880), cell("AI-powered expense capture and evaluation", "EBF5FB", 2160), cell("🛠️", "EBF5FB", 720)]),
      hrow([cell("Phase 6", null, 1440), cell("Push notifications and Firebase", null, 2160), cell("Firebase integration for streak reminders, SMS confirmation prompts, and budget alerts", null, 2880), cell("Full notification system", null, 2160), cell("📋", null, 720)]),
    ]
  }),
  blankLine(),
  heading2("8.2  Current Implementation Status"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [4320, 1440, 3600],
    rows: [
      hrow([[4320, "Feature"], [1440, "Status"], [3600, "Notes"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("User Authentication (JWT Register/Login/Auto-Login)", "E9F7EF", 4320), cell("✅ Complete", "E9F7EF", 1440), cell("Fully functional stateless authentication", "E9F7EF", 3600)]),
      hrow([cell("Home Dashboard (dynamic stats, streak calendar, XP/HP)", null, 4320), cell("✅ Complete", null, 1440), cell("Includes loading/error/retry states", null, 3600)]),
      hrow([cell("Expense Tracking (manual entry + SMS confirmation)", "E9F7EF", 4320), cell("✅ Complete", "E9F7EF", 1440), cell("Full tracking with XP award logic", "E9F7EF", 3600)]),
      hrow([cell("Level System (100 levels, dynamic map, Zone grouping)", null, 4320), cell("✅ Complete", null, 1440), cell("100 levels seeded via seed_levels command", null, 3600)]),
      hrow([cell("Level Detail (lessons, MCQ quizzes, XP awards)", "E9F7EF", 4320), cell("✅ Complete", "E9F7EF", 1440), cell("Interactive quiz system with XP on completion", "E9F7EF", 3600)]),
      hrow([cell("Admin Panel (Jazzmin with custom icons)", null, 4320), cell("✅ Complete", null, 1440), cell("Mobile-responsive custom admin interface", null, 3600)]),
      hrow([cell("HP Damage Logic (missed logs, overbudget, streak breaks)", "E9F7EF", 4320), cell("✅ Complete", "E9F7EF", 1440), cell("Implemented in backend services.py", "E9F7EF", 3600)]),
      hrow([cell("AI Layer — Gemini API (SMS parsing, voice input)", null, 4320), cell("🛠️ In Progress", null, 1440), cell("Logic stubs created; ready for Gemini API keys", null, 3600)]),
      hrow([cell("Push Notifications (Firebase streak reminders)", "EBF5FB", 4320), cell("📋 Planned", "EBF5FB", 1440), cell("Architecture defined; implementation next phase", "EBF5FB", 3600)]),
      hrow([cell("LLM-based Gate Evaluations (5th-level scenario scoring)", null, 4320), cell("📋 Planned", null, 1440), cell("Design complete; requires AI layer completion", null, 3600)]),
    ]
  }),
  blankLine(),
  heading2("8.3  Prototype or Validation Activity"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2880, 6480],
    rows: [
      hrow([cell("Type", "D5E8F0", 2880, true), cell("Android functional prototype tested on physical device via local Wi-Fi (10.207.123.251)", "D5E8F0", 6480)]),
      hrow([cell("What Was Built and Tested", null, 2880, true), cell("A complete functional Android app was built using Kotlin + Jetpack Compose, connected to a Django REST backend on a local development server. Covers authentication, expense tracking, home dashboard, streak system, XP/HP mechanics, and the full 100-level curriculum map with quizzes.", null, 6480)]),
      hrow([cell("How It Was Evaluated", "D5E8F0", 2880, true), cell("The prototype was tested on a physical Android device. Networking was migrated from an emulator IP to a local Wi-Fi IP for physical testing. Evaluation covered authentication flow reliability, expense entry accuracy, XP/HP award/deduction correctness, quiz interaction, and streak tracking.", "D5E8F0", 6480)]),
      hrow([cell("Key Findings", null, 2880, true), cell("The full core feature set operates correctly. An IllegalStateException was identified and resolved by aligning backend JSON (Stats List) with frontend data models. LevelNode and LevelDetail icon bugs were fixed. HomeContent was upgraded with robust loading/error/retry states. Unused imports were cleaned.", null, 6480)]),
      hrow([cell("Changes Made", "D5E8F0", 2880, true), cell("Networking migrated to physical device IP; data models aligned between backend and frontend; UI components refined for error states; level system seeding automated; admin panel icon customisation completed.", "D5E8F0", 6480)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 9: EXPECTED IMPACT AND RISK ASSESSMENT ──────────────────────────
const ch9 = [
  chapterHeader("9", "EXPECTED IMPACT AND RISK ASSESSMENT", "From D5 Sections 7 and 8 — measurable outcomes and assumption register"),
  blankLine(),
  heading2("9.1  Expected Impact by Stakeholder"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [1800, 2520, 2520, 2520],
    rows: [
      hrow([[1800, "Stakeholder"], [2520, "Current Situation"], [2520, "Expected Change After Solution"], [2520, "How It Will Be Measured"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Students", "EBF5FB", 1800), cell("72% do not track expenses; 65% experience financial stress; 48% run out of money early", "EBF5FB", 2520), cell("Automated tracking reduces effort; adaptive savings targets provide clear goals; XP/HP system builds consistent habits", "EBF5FB", 2520), cell("% students maintaining 7+ day streaks; reduction in reported end-of-month shortfalls; XP level progression rate", "EBF5FB", 2520)]),
      hrow([cell("Parents", null, 1800), cell("Receive frequent requests for extra money from students who have run out", null, 2520), cell("Improved student financial discipline reduces dependency and emergency allowance requests", null, 2520), cell("Student survey on allowance request frequency before and after platform adoption", null, 2520)]),
      hrow([cell("Educational Institutions", "EBF5FB", 1800), cell("No financial wellness programme; student financial stress affects academic performance", "EBF5FB", 2520), cell("Platform provides a structured, measurable financial wellness initiative for students", "EBF5FB", 2520), cell("Academic performance correlation with financial stress reduction metrics", "EBF5FB", 2520)]),
      hrow([cell("Future Employers / Society", null, 1800), cell("Graduates enter workforce with poor financial discipline, leading to long-term economic instability", null, 2520), cell("Graduates who completed the platform's curriculum bring structured financial habits to their professional lives", null, 2520), cell("Longitudinal study on savings rates of platform users vs. non-users post-graduation", null, 2520)]),
    ]
  }),
  blankLine(),
  heading2("9.2  SDG Alignment"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [1440, 2880, 5040],
    rows: [
      hrow([[1440, "SDG No."], [2880, "SDG Title"], [5040, "How This Project Contributes"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("SDG 1", "FEF9E7", 1440), cell("No Poverty", "FEF9E7", 2880), cell("Financial discipline and savings habits built during college reduce the risk of financial hardship in early career", "FEF9E7", 5040)]),
      hrow([cell("SDG 4", "EBF5FB", 1440), cell("Quality Education", "EBF5FB", 2880), cell("100-level financial literacy curriculum with interactive lessons and quizzes fills the gap left by college curricula", "EBF5FB", 5040)]),
      hrow([cell("SDG 8", "E9F7EF", 1440), cell("Decent Work and Economic Growth", "E9F7EF", 2880), cell("Students equipped with savings and budgeting skills are more economically productive and financially resilient workers", "E9F7EF", 5040)]),
      hrow([cell("SDG 10", "F4ECF7", 1440), cell("Reduced Inequalities", "F4ECF7", 2880), cell("An equal-access mobile platform enables all students regardless of financial background to develop money management skills", "F4ECF7", 5040)]),
    ]
  }),
  blankLine(),
  heading2("9.3  Assumptions and Risk Register"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2160, 1800, 1800, 2160, 1440],
    rows: [
      hrow([[2160, "Assumption"], [1800, "Why It Matters"], [1800, "Risk If Wrong"], [2160, "Mitigation Plan"], [1440, "Stage"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Students grant SMS read permission", "EBF5FB", 2160), cell("Core automation depends on it", "EBF5FB", 1800), cell("Tracking reverts to manual-only", "EBF5FB", 1800), cell("Smooth permission UX; fallback to manual entry always available", "EBF5FB", 2160), cell("D4", "EBF5FB", 1440)]),
      hrow([cell("Gemini AI parses bank SMS accurately", null, 2160), cell("Data accuracy for expense records", null, 1800), cell("Incorrect records reduce trust", null, 1800), cell("Extensive SMS sample testing with major Indian banks; human confirmation step before saving", null, 2160), cell("D5", null, 1440)]),
      hrow([cell("Gamification sustains engagement beyond onboarding", "EBF5FB", 2160), cell("Long-term habit formation requires sustained engagement", "EBF5FB", 1800), cell("Drop-off after novelty phase", "EBF5FB", 1800), cell("Progressive difficulty in zones; streak freeze mechanic; push notification reminders", "EBF5FB", 2160), cell("D4", "EBF5FB", 1440)]),
      hrow([cell("Phase-adaptive targets are motivating not discouraging", null, 2160), cell("Targets must feel achievable to drive behaviour", null, 1800), cell("Students feel overwhelmed and disengage", null, 1800), cell("Gradual phase escalation (10% → 25%); in-app explainers for each target", null, 2160), cell("D5", null, 1440)]),
      hrow([cell("Backend scales to concurrent users during college adoption", "EBF5FB", 2160), cell("Reliability required for institutional deployment", "EBF5FB", 1800), cell("System downtime reduces streak momentum", "EBF5FB", 1800), cell("Migrate from SQLite3 to PostgreSQL for production; implement load testing before rollout", "EBF5FB", 2160), cell("D5", "EBF5FB", 1440)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 10: RESULT AND CONCLUSION ────────────────────────────────────────
const ch10 = [
  chapterHeader("10", "RESULT AND CONCLUSION", "Synthesis of the complete D1–D5 journey"),
  blankLine(),
  heading2("10.1  Problem-to-Solution Traceability"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2160, 3600, 3600],
    rows: [
      hrow([[2160, "Stage"], [3600, "Key Output"], [3600, "How It Led to the Next Stage"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("D1 — Observation", "EBF5FB", 2160), cell("Survey data from 100 students revealing 72% no tracking, 65% stress, 48% money-out-early, 30% savers", "EBF5FB", 3600), cell("Established evidence base that the problem is real, widespread, and quantifiable; identified the five key friction points", "EBF5FB", 3600)]),
      hrow([cell("D2 — Structuring (SCOPES)", null, 2160), cell("SCOPES analysis mapping constraints, pain points, and stakeholder impacts across the student financial lifecycle", null, 3600), cell("Narrowed problem focus to tracking failure as the primary lever; eliminated lower-impact areas from scope", null, 3600)]),
      hrow([cell("D3 — Problem Definition", "EBF5FB", 2160), cell("Precise problem statement: absence of structured expense tracking and financial literacy mechanism for students with irregular income", "EBF5FB", 3600), cell("Provided an unambiguous target for the ideation stage; all ideas evaluated against this definition", "EBF5FB", 3600)]),
      hrow([cell("D4 — Ideation", null, 2160), cell("Four ideas generated and evaluated using Prevent→Detect→Respond→Improve schema; I3 selected as the most complete and original", null, 3600), cell("Justified the selection of the gamified financial management system over simpler alternatives; established key trade-offs", null, 3600)]),
      hrow([cell("D5 — Solution Blueprint", "EBF5FB", 2160), cell("Full system architecture: Android app (Kotlin+Jetpack Compose), Django backend, XP/HP mechanics, 100-level curriculum, adaptive targets, AI integration plan", "EBF5FB", 3600), cell("Translated the defined problem into a concrete, built, and tested engineering product", "EBF5FB", 3600)]),
    ]
  }),
  blankLine(),
  heading2("10.2  Summary of Results"),
  boxedPara("The project identified a compound problem in student financial management: the simultaneous absence of expense tracking, financial education, and habit-forming incentives. Survey evidence from 100 students quantified this gap (72% no tracking, 65% financial stress, only 30% active savers). The design thinking process traced this problem through five structured stages to produce FinanceForStudent — a production-functional Android application with a Django backend.\n\nThe implemented system demonstrates that automatic expense tracking (SMS + manual entry), gamified habit reinforcement (XP/HP/Streaks/Zones), adaptive savings targets (10%–25% by academic phase), and a 100-level financial literacy curriculum can be integrated into a single, coherent mobile platform. Core features are fully implemented and validated on physical hardware. The AI layer (Gemini API for SMS/voice parsing) is architecturally complete with stubs ready for live API key integration. The system is ready for student pilot deployment pending Firebase push notification integration and Gemini API activation."),
  blankLine(),
  heading2("10.3  Limitations"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3120, 3120, 3120],
    rows: [
      hrow([[3120, "Limitation"], [3120, "Why It Exists"], [3120, "How It Affects the Project"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Gemini AI integration is stub-only", "EBF5FB", 3120), cell("API key not yet activated in development environment", "EBF5FB", 3120), cell("SMS and voice parsing cannot be fully automated until API keys are integrated", "EBF5FB", 3120)]),
      hrow([cell("Push notifications not yet implemented", null, 3120), cell("Firebase integration planned for Phase 6", null, 3120), cell("Streak reminders and SMS confirmation prompts require manual app access for now", null, 3120)]),
      hrow([cell("SQLite3 database (development only)", "EBF5FB", 3120), cell("Appropriate for local development; not production-grade at scale", "EBF5FB", 3120), cell("Migration to PostgreSQL required before full institutional deployment", "EBF5FB", 3120)]),
      hrow([cell("iOS platform not covered", null, 3120), cell("Kotlin + Jetpack Compose is Android-specific", null, 3120), cell("Platform is limited to Android users; iOS requires separate development", null, 3120)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 11: FUTURE WORK ──────────────────────────────────────────────────
const ch11 = [
  chapterHeader("11", "FUTURE WORK", "What comes next beyond D5"),
  blankLine(),
  heading2("11.1  Immediate Next Steps"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3600, 2160, 3600],
    rows: [
      hrow([[3600, "Next Step"], [2160, "Purpose"], [3600, "What It Produces"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Activate Gemini API and replace stubs in backend/tracking/views.py", "EBF5FB", 3600), cell("Enable AI-powered expense capture", "EBF5FB", 2160), cell("Fully automated SMS and voice transaction parsing", "EBF5FB", 3600)]),
      hrow([cell("Integrate Firebase for push notifications", null, 3600), cell("Drive streak retention and user re-engagement", null, 2160), cell("Streak reminder notifications and SMS confirmation prompts", null, 3600)]),
      hrow([cell("Implement LLM-based Gate Evaluation for 5th-level checkpoints", "EBF5FB", 3600), cell("Validate practical financial knowledge at key progression gates", "EBF5FB", 2160), cell("Scenario-based LLM scoring for gate passage decisions", "EBF5FB", 3600)]),
      hrow([cell("Migrate database from SQLite3 to PostgreSQL", null, 3600), cell("Production-grade database for institutional deployment", null, 2160), cell("Scalable, reliable database infrastructure", null, 3600)]),
      hrow([cell("Conduct structured pilot with 50+ students", "EBF5FB", 3600), cell("Validate system effectiveness against survey baseline", "EBF5FB", 2160), cell("Pilot report: streak rates, XP progression, savings improvement", "EBF5FB", 3600)]),
    ]
  }),
  blankLine(),
  heading2("11.2  Longer-Term Development"),
  boxedPara("In its fully developed form, FinanceForStudent would evolve into a comprehensive student financial operating system. The platform would incorporate peer financial challenges and collaborative savings goals to leverage positive social pressure — the same force that currently drives impulsive spending — for constructive financial behaviour. Advanced analytics would provide personalised spending insights and AI-driven recommendations for budget reallocation. An iOS version using Swift and SwiftUI would expand reach to Apple device users. The curriculum would be expanded beyond 100 levels to cover investment basics, tax awareness, and credit management — completing the full \"Track → Save → Invest\" learning journey. Integration with UPI payment APIs could enable real-time transaction detection without SMS dependency. Institutional partnerships with colleges could enable verified academic phase data and aggregated financial health dashboards for student welfare teams."),
  blankLine(),
  heading2("11.3  Research and Publication Opportunities"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [3600, 2160, 3600],
    rows: [
      hrow([[3600, "Opportunity"], [2160, "Type"], [3600, "What Specifically Could Be Contributed"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Gamification for financial habit formation in young adults", "EBF5FB", 3600), cell("Research", "EBF5FB", 2160), cell("Empirical study of XP/HP/streak mechanics on savings behaviour improvement among college students", "EBF5FB", 3600)]),
      hrow([cell("Phase-adaptive savings target framework", null, 3600), cell("Research / Patent", null, 2160), cell("Novel algorithm for computing personalised savings targets based on academic phase and rolling income averages", null, 3600)]),
      hrow([cell("FinanceForStudent platform", "EBF5FB", 3600), cell("Product", "EBF5FB", 2160), cell("Full production Android application with open-source backend for academic deployment", "EBF5FB", 3600)]),
      hrow([cell("LLM-based financial scenario gate evaluation", null, 3600), cell("Research", null, 2160), cell("Study on using large language models as evaluators of practical financial decision-making in curriculum-based learning", null, 3600)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 12: LEARNING OUTCOMES ────────────────────────────────────────────
const ch12 = [
  chapterHeader("12", "LEARNING OUTCOMES OF DESIGN THINKING", "Structured reflection on the D1–D5 journey"),
  blankLine(),
  heading2("12.1  Stage-by-Stage Reflection"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [1800, 2520, 2520, 2520],
    rows: [
      hrow([[1800, "Stage"], [2520, "What We Assumed at the Start"], [2520, "What We Discovered"], [2520, "How It Changed Our Thinking"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("D1 — Observation", "EBF5FB", 1800), cell("We assumed students were simply unaware of budgeting apps that exist in the market", "EBF5FB", 2520), cell("We discovered the core problem is not awareness of tools but the absence of a tool designed for irregular student income and habit-building", "EBF5FB", 2520), cell("We shifted from recommending an existing app to designing one from scratch grounded in student financial reality", "EBF5FB", 2520)]),
      hrow([cell("D2 — Structuring", null, 1800), cell("We assumed all identified friction points were equally important and should all be solved", null, 2520), cell("We discovered that tracking failure (F1) was the primary leverage point — solving it would cascade improvements to all other frictions", null, 2520), cell("We learned to prioritise evidence-first rather than trying to solve everything simultaneously", null, 2520)]),
      hrow([cell("D3 — Problem Definition", "EBF5FB", 1800), cell("We assumed the problem was simply 'students don't save money'", "EBF5FB", 2520), cell("We discovered the precise problem is the absence of a structured tracking mechanism — not lack of money or willpower", "EBF5FB", 2520), cell("We learned to define problems by the missing mechanism, not the surface symptom", "EBF5FB", 2520)]),
      hrow([cell("D4 — Ideation", null, 1800), cell("We assumed a simple reminder app would be sufficient to solve the tracking problem", null, 2520), cell("We discovered that reminders alone (I1) have no mechanism to actually change behaviour — they just nag. Automation + gamification (I3) creates genuine behaviour change", null, 2520), cell("We learned that ideas must differ in mechanism, not just interface or feature count", null, 2520)]),
      hrow([cell("D5 — Solution Blueprint", "EBF5FB", 1800), cell("We assumed the hardest part of D5 would be the UI design", "EBF5FB", 2520), cell("We discovered that system architecture — how components connect, how data flows, how the game engine interacts with the curriculum — is far more complex than the interface", "EBF5FB", 2520), cell("We learned to think in terms of mechanism, data flow, and stakeholder roles rather than screens and features", "EBF5FB", 2520)]),
    ]
  }),
  blankLine(),
  heading2("12.2  Key Personal Learning Outcomes"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2880, 6480],
    rows: [
      hrow([[2880, "Team Member"], [6480, "Key Learning Outcome"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Team Member 1", "EBF5FB", 2880), cell("I initially believed the hardest part of this project would be coding the Android app. What I discovered through D1 was that understanding the problem deeply — through real evidence from 100 students — was far harder and far more important. Without that survey data, our solution would have been a generic budgeting app that nobody would have used. Design thinking taught me that evidence must precede every decision.", "EBF5FB", 6480)]),
      hrow([cell("Team Member 2", null, 2880), cell("During ideation, I kept defaulting to the same idea with different interfaces — a reminder app, a tracker app, a quiz app. The D4 process forced me to articulate the mechanism of each idea. That discipline revealed that I3 was categorically different from I1, I2, and I4 — not just in features but in how it changes behaviour. I will never conflate interface variety with idea variety again.", null, 6480)]),
      hrow([cell("Team Member 3", "EBF5FB", 2880), cell("The SCOPES framework in D2 was the most valuable tool I encountered in this project. Before applying it, all our observations felt equally important and overwhelming. SCOPES forced us to structurally organise them into situation, constraints, pain points, and evidence strength. Once organised, the focus area became obvious. I now use structured frameworks whenever I face ambiguous, multi-variable problems.", "EBF5FB", 6480)]),
      hrow([cell("Team Member 4", null, 2880), cell("I learned that a well-defined problem is already halfway to a solution. Our D3 problem statement — the absence of a structured tracking mechanism — directly implied the solution must introduce that mechanism. Once the problem was precise, evaluating ideas in D4 became straightforward: does this idea introduce the missing mechanism or not? Design thinking is not just creative; it is rigorous.", null, 6480)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 13: TRACK DECLARATION ────────────────────────────────────────────
const ch13 = [
  chapterHeader("13", "TRACK DECLARATION AND PUBLICATIONS", "Product / Patent / Publication — what this project contributes"),
  blankLine(),
  heading2("13.1  Track Declaration"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [2880, 6480],
    rows: [
      hrow([cell("Track Declared at R1", "D5E8F0", 2880, true), cell("Product", "D5E8F0", 6480)]),
      hrow([cell("Status", null, 2880, true), cell("Confirmed — functional Android prototype built and validated on physical device", null, 6480)]),
      hrow([cell("What This Project Has Produced", "D5E8F0", 2880, true), cell("A production-functional Android application (Kotlin + Jetpack Compose) connected to a Django REST Framework backend with JWT authentication, SQLite3 database, Jazzmin admin panel, XP/HP game engine, 100-level seeded curriculum, adaptive savings target system, streak tracking, and Gemini AI stubs for SMS and voice expense parsing.", "D5E8F0", 6480)]),
      hrow([cell("What Remains to Be Done", null, 2880, true), cell("(1) Activate Gemini API keys for live SMS/voice parsing. (2) Integrate Firebase for push notifications. (3) Implement LLM-based gate evaluations. (4) Migrate to PostgreSQL for production deployment. (5) Conduct structured student pilot.", null, 6480)]),
      hrow([cell("Trigger for Next Step", "D5E8F0", 2880, true), cell("Gemini API activation and positive feedback from a 50-student pilot confirming measurable improvement in expense tracking consistency and financial stress reduction.", "D5E8F0", 6480)]),
    ]
  }),
  blankLine(),
  heading2("13.2  Publications or Communications"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [1440, 3600, 1440, 3880],
    rows: [
      hrow([[1440, "Type"], [3600, "Title / Description"], [1440, "Status"], [3880, "Target Venue / Platform"]].map(([w, t]) =>
        new TableCell({ borders, width: { size: w, type: WidthType.DXA }, shading: { fill: "1B4F72", type: ShadingType.CLEAR }, margins: { top: 80, bottom: 80, left: 120, right: 120 }, children: [new Paragraph({ children: [new TextRun({ text: t, bold: true, font: "Arial", size: 18, color: "FFFFFF" })] })] })
      )),
      hrow([cell("Journal Paper", "EBF5FB", 1440), cell("Gamified Financial Literacy Platform for College Students: Design, Implementation, and Habit Impact", "EBF5FB", 3600), cell("Planned", "EBF5FB", 1440), cell("IEEE / Springer Journal on Mobile Applications and Education Technology", "EBF5FB", 3880)]),
      hrow([cell("Conference Paper", null, 1440), cell("Adaptive Savings Targets for Phase-Dependent Student Income: A Design Thinking Approach", null, 3600), cell("Planned", null, 1440), cell("National / International Conference on AI & FinTech", null, 3880)]),
      hrow([cell("Product / Demo", "EBF5FB", 1440), cell("FinanceForStudent Android Application — Prototype Demonstration", "EBF5FB", 3600), cell("In Progress", "EBF5FB", 1440), cell("GitHub / Academic Expo / College Tech Day", "EBF5FB", 3880)]),
      hrow([cell("Patent (Under Consideration)", null, 1440), cell("System and Method for Phase-Adaptive Gamified Financial Habit Formation in Educational Mobile Applications", null, 3600), cell("Under Consideration", null, 1440), cell("Indian Patent Office", null, 3880)]),
    ]
  }),
  pageBreak(),
];

// ─── CHAPTER 14: REFERENCES ───────────────────────────────────────────────────
const ch14 = [
  chapterHeader("14", "REFERENCES", "IEEE format — journal papers, conference papers, and websites"),
  blankLine(),
  heading2("14.1  Journal and Conference Papers"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [CONTENT_WIDTH],
    rows: [hrow([new TableCell({
      borders: { top: headerBorder, bottom: headerBorder, left: headerBorder, right: headerBorder },
      shading: { fill: "F2F3F4", type: ShadingType.CLEAR },
      margins: { top: 160, bottom: 160, left: 200, right: 200 },
      width: { size: CONTENT_WIDTH, type: WidthType.DXA },
      children: [
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[1] A. Lusardi and O. Mitchell, \"The Economic Importance of Financial Literacy: Theory and Evidence,\" Journal of Economic Literature, vol. 52, no. 1, pp. 5–44, Mar. 2014.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[2] S. Deterding, D. Dixon, R. Khaled, and L. Nacke, \"From Game Design Elements to Gamefulness: Defining Gamification,\" Proc. 15th Int. Academic MindTrek Conf., Tampere, Finland, 2011, pp. 9–15.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[3] S. L. Worthy, J. Jonkman, and L. Blinn-Pike, \"Sensation-Seeking, Risk-Taking, and Problematic Financial Behaviors of College Students,\" Journal of Family and Economic Issues, vol. 31, no. 2, pp. 161–170, 2010.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[4] J. Hamari, J. Koivisto, and H. Sarsa, \"Does Gamification Work? — A Literature Review of Empirical Studies on Gamification,\" Proc. 47th Hawaii Int. Conf. System Sciences, 2014, pp. 3025–3034.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[5] Y. Copur-Gencturk, J. Cimpian, S. Lubienski, and I. Thacker, \"The Role of Financial Education in Saving Behavior Among Young Adults,\" Journal of Consumer Affairs, vol. 54, no. 3, pp. 1000–1020, 2020.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[6] T. Brown, \"Design Thinking,\" Harvard Business Review, vol. 86, no. 6, pp. 84–92, Jun. 2008.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[7] J. Liedtka, \"Why Design Thinking Works,\" Harvard Business Review, vol. 96, no. 5, pp. 72–79, Sep.–Oct. 2018.", font: "Arial", size: 18 })] }),
      ]
    })])]
  }),
  blankLine(),
  heading2("14.2  Websites and Online Sources"),
  new Table({
    width: { size: CONTENT_WIDTH, type: WidthType.DXA },
    columnWidths: [CONTENT_WIDTH],
    rows: [hrow([new TableCell({
      borders: { top: headerBorder, bottom: headerBorder, left: headerBorder, right: headerBorder },
      shading: { fill: "F2F3F4", type: ShadingType.CLEAR },
      margins: { top: 160, bottom: 160, left: 200, right: 200 },
      width: { size: CONTENT_WIDTH, type: WidthType.DXA },
      children: [
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[8] Google, \"Gemini API Documentation,\" [Online]. Available: https://ai.google.dev/gemini-api/docs. Accessed: May 2, 2026.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[9] JetBrains, \"Kotlin Documentation,\" [Online]. Available: https://kotlinlang.org/docs/. Accessed: May 2, 2026.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[10] Django Software Foundation, \"Django REST Framework Documentation,\" [Online]. Available: https://www.django-rest-framework.org/. Accessed: May 2, 2026.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[11] Android Developers, \"Jetpack Compose Documentation,\" [Online]. Available: https://developer.android.com/jetpack/compose. Accessed: May 2, 2026.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[12] Google Firebase, \"Firebase Cloud Messaging Documentation,\" [Online]. Available: https://firebase.google.com/docs/cloud-messaging. Accessed: May 2, 2026.", font: "Arial", size: 18 })] }),
        new Paragraph({ spacing: { before: 60, after: 60 }, children: [new TextRun({ text: "[13] National Payments Corporation of India, \"UPI Product Statistics,\" [Online]. Available: https://www.npci.org.in/what-we-do/upi/product-statistics. Accessed: May 2, 2026.", font: "Arial", size: 18 })] }),
      ]
    })])]
  }),
];

// ─── ASSEMBLE DOCUMENT ─────────────────────────────────────────────────────────
const doc = new Document({
  numbering: {
    config: [
      {
        reference: "bullets",
        levels: [{
          level: 0, format: LevelFormat.BULLET, text: "•", alignment: AlignmentType.LEFT,
          style: { paragraph: { indent: { left: 720, hanging: 360 } } }
        }]
      }
    ]
  },
  styles: {
    default: { document: { run: { font: "Arial", size: 20 } } },
    paragraphStyles: [
      { id: "Heading1", name: "Heading 1", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { size: 32, bold: true, font: "Arial", color: "1B4F72" },
        paragraph: { spacing: { before: 360, after: 180 }, outlineLevel: 0 } },
      { id: "Heading2", name: "Heading 2", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { size: 26, bold: true, font: "Arial", color: "1B4F72" },
        paragraph: { spacing: { before: 240, after: 120 }, outlineLevel: 1 } },
    ]
  },
  sections: [{
    properties: {
      page: {
        size: { width: 12240, height: 15840 },
        margin: { top: 1440, right: 1080, bottom: 1440, left: 1440 }
      }
    },
    children: [
      ...titlePage,
      ...bonafide,
      ...abstract,
      ...toc,
      ...ch1,
      ...ch2,
      ...ch3,
      ...ch4,
      ...ch5,
      ...ch6,
      ...ch7,
      ...ch8,
      ...ch9,
      ...ch10,
      ...ch11,
      ...ch12,
      ...ch13,
      ...ch14,
    ]
  }]
});

Packer.toBuffer(doc).then(buffer => {
  fs.writeFileSync('./FinanceForStudent_Final_Report.docx', buffer);
  console.log('Report generated successfully!');
}).catch(err => {
  console.error('Error:', err);
  process.exit(1);
});
