#!/usr/bin/env python3
"""Build the print-ready PROG209 report DOCX and, optionally, a PDF copy."""
from __future__ import annotations

from datetime import datetime
from pathlib import Path
import argparse
import re
import subprocess
import tempfile

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor

ROOT = Path(__file__).resolve().parent.parent
REPORT = ROOT / "docs" / "report.md"


def set_run_font(run, name="Tahoma", size=10, bold=None):
    run.font.name = name
    run.font.size = Pt(size)
    if bold is not None:
        run.bold = bold
    rpr = run._element.get_or_add_rPr()
    fonts = rpr.rFonts
    if fonts is None:
        fonts = OxmlElement("w:rFonts")
        rpr.insert(0, fonts)
    for key in ("ascii", "hAnsi", "cs", "eastAsia"):
        fonts.set(qn(f"w:{key}"), name)


def add_formatted_text(paragraph, text):
    """Support the report's simple **bold** and `code` Markdown inline spans."""
    token = re.compile(r"(\*\*.+?\*\*|`[^`]+`)")
    last = 0
    for match in token.finditer(text):
        if match.start() > last:
            paragraph.add_run(text[last:match.start()])
        value = match.group(0)
        if value.startswith("**"):
            run = paragraph.add_run(value[2:-2])
            run.bold = True
        else:
            paragraph.add_run(value[1:-1])
        last = match.end()
    if last < len(text):
        paragraph.add_run(text[last:])
    for run in paragraph.runs:
        set_run_font(run)


def add_field(paragraph, instruction, cached=""):
    run = paragraph.add_run()
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = f" {instruction} "
    separate = OxmlElement("w:fldChar")
    separate.set(qn("w:fldCharType"), "separate")
    value = OxmlElement("w:t")
    value.text = cached
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    run._r.extend((begin, instr, separate, value, end))
    set_run_font(run)


def add_toc(paragraph):
    # Keep the field live for Word/LibreOffice and cache a useful section list
    # so unrefreshed viewers still show navigable contents instead of a warning.
    run = paragraph.add_run()
    begin = OxmlElement("w:fldChar"); begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText"); instr.set(qn("xml:space"), "preserve")
    instr.text = ' TOC \\o "1-1" \\h \\z \\u '
    separate = OxmlElement("w:fldChar"); separate.set(qn("w:fldCharType"), "separate")
    run._r.extend((begin, instr, separate))
    entries = [
        "1. Executive summary", "2. Problem, objectives and boundaries",
        "3. Architecture and separation of concerns", "4. Event-driven programming and interface",
        "5. Inheritance and polymorphism", "6. Persistence, integrity and concurrency",
        "7. Accessibility and digital-public-goods principles", "8. Testing and verified results",
        "9. Screenshots and demonstration evidence", "10. Conclusion and future work", "References",
    ]
    for index, entry in enumerate(entries):
        if index:
            run._r.append(OxmlElement("w:br"))
        value = OxmlElement("w:t"); value.text = entry
        run._r.append(value)
    end = OxmlElement("w:fldChar"); end.set(qn("w:fldCharType"), "end")
    run._r.append(end)
    set_run_font(run)


def set_update_fields(document):
    settings = document.settings._element
    existing = settings.find(qn("w:updateFields"))
    if existing is None:
        existing = OxmlElement("w:updateFields")
        settings.append(existing)
    existing.set(qn("w:val"), "true")


def configure_styles(document):
    section = document.sections[0]
    section.page_width, section.page_height = Inches(8.27), Inches(11.69)
    section.top_margin = section.bottom_margin = Inches(0.7)
    section.left_margin = section.right_margin = Inches(0.8)

    for name in ("Normal", "Title", "Heading 1", "Heading 2", "List Bullet", "List Number"):
        style = document.styles[name]
        style.font.name = "Tahoma"
        style.font.size = Pt(10)
        style.font.color.rgb = RGBColor(26, 43, 63)
        if name != "Normal":
            style.font.bold = True
        fmt = style.paragraph_format
        fmt.line_spacing = 1.15
        fmt.space_after = Pt(6 if name == "Normal" else 4)
        if name.startswith("Heading"):
            fmt.space_before = Pt(8)
            fmt.keep_with_next = True
    document.styles["Normal"].paragraph_format.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY


def add_live_page_footer(document):
    footer = document.sections[0].footer.paragraphs[0]
    footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
    footer.paragraph_format.line_spacing = 1.15
    footer.add_run("MarketFlow | PROG209 | Page ")
    add_field(footer, "PAGE", "1")
    for run in footer.runs:
        set_run_font(run)


def add_live_toc(document):
    heading = document.add_paragraph()
    heading.style = document.styles["Heading 1"]
    heading.alignment = WD_ALIGN_PARAGRAPH.LEFT
    add_formatted_text(heading, "Contents")
    toc = document.add_paragraph()
    toc.alignment = WD_ALIGN_PARAGRAPH.LEFT
    toc.paragraph_format.line_spacing = 1.15
    add_toc(toc)


def build(pdf=False):
    document = Document()
    configure_styles(document)
    set_update_fields(document)
    add_live_page_footer(document)

    lines = REPORT.read_text(encoding="utf-8").splitlines()
    paragraph_buffer: list[str] = []
    toc_added = False

    def flush():
        if paragraph_buffer:
            paragraph = document.add_paragraph()
            paragraph.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
            paragraph.paragraph_format.line_spacing = 1.15
            add_formatted_text(paragraph, " ".join(paragraph_buffer))
            paragraph_buffer.clear()

    for line in lines:
        stripped = line.strip()
        if not stripped:
            flush()
            continue
        if stripped.startswith("# "):
            flush()
            paragraph = document.add_paragraph(style="Title")
            paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
            add_formatted_text(paragraph, stripped[2:])
            continue
        if stripped.startswith("## "):
            flush()
            if not toc_added and stripped[3:].startswith("1. Executive summary"):
                add_live_toc(document)
                toc_added = True
            paragraph = document.add_paragraph(style="Heading 1")
            paragraph.alignment = WD_ALIGN_PARAGRAPH.LEFT
            add_formatted_text(paragraph, stripped[3:])
            if stripped[3:].startswith("1. Executive summary"):
                paragraph.paragraph_format.page_break_before = True
            continue
        if stripped.startswith("### "):
            flush()
            paragraph = document.add_paragraph(style="Heading 2")
            paragraph.alignment = WD_ALIGN_PARAGRAPH.LEFT
            add_formatted_text(paragraph, stripped[4:])
            continue
        if stripped.startswith("**") and stripped.endswith("**") is False and ":**" in stripped:
            flush()
            paragraph = document.add_paragraph()
            paragraph.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
            add_formatted_text(paragraph, stripped)
            continue
        if stripped.startswith("- "):
            flush()
            paragraph = document.add_paragraph(style="List Bullet")
            paragraph.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
            paragraph.paragraph_format.line_spacing = 1.15
            add_formatted_text(paragraph, stripped[2:])
            continue
        paragraph_buffer.append(stripped)
    flush()

    screenshots = [
        ("01-checkout.png", "Inventory and checkout workspace", "MarketFlow checkout window showing the inventory table and current sale panel."),
        ("02-cart.png", "Populated cart with 10 percent discount", "Checkout screen showing a synthetic product in the cart with a 10 percent discount."),
        ("03-receipt.png", "Persisted receipt and calculated change", "Synthetic saved receipt showing sale totals and change due."),
        ("04-history.png", "Sales history from the test database", "Sales history table showing test transactions."),
        ("05-accessibility.png", "Help and accessibility options", "Help view showing keyboard guidance and accessibility options."),
        ("06-history-pagination.png", "First page of 55 synthetic sale headers", "First history page with synthetic receipts and Older/Newer navigation."),
        ("07-older-history.png", "Older page with the remaining five synthetic headers", "Older history page showing five remaining synthetic receipts."),
    ]
    existing = [(ROOT / "docs" / "screenshots" / f, caption, alt) for f, caption, alt in screenshots if (ROOT / "docs" / "screenshots" / f).exists()]
    if existing:
        latest = max(path.stat().st_mtime for path, _, _ in existing)
        capture_date = datetime.fromtimestamp(latest).date().isoformat()
        current_capture = latest >= datetime(2026, 12, 4).timestamp()
        appendix_note = (
            f"Captured by the automated Swing tests on or after {capture_date}; synthetic data only."
            if current_capture else
            f"Existing automated screenshots are dated {capture_date} and use synthetic data. They predate the 4 December 2026 visual theme refinements; capture fresh images from the current build before final printing."
        )
        for image, caption, alt in existing:
            document.add_page_break()
            title = document.add_paragraph(style="Heading 1")
            title.alignment = WD_ALIGN_PARAGRAPH.LEFT
            add_formatted_text(title, "Screenshot appendix — " + caption)
            note = document.add_paragraph()
            note.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
            add_formatted_text(note, appendix_note)
            picture_paragraph = document.add_paragraph()
            picture_paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
            picture_paragraph.add_run().add_picture(str(image), width=Inches(6.5))
            inline = picture_paragraph.runs[-1]._r.xpath(".//wp:docPr")
            if inline:
                inline[0].set("descr", alt)
                inline[0].set("title", caption)
            caption_paragraph = document.add_paragraph()
            caption_paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
            add_formatted_text(caption_paragraph, caption)

    # Apply the mandated format to all paragraphs, including front matter and captions.
    for paragraph in document.paragraphs:
        paragraph.paragraph_format.line_spacing = 1.15
        if paragraph.style.name not in ("Title", "Heading 1", "Heading 2") and paragraph.alignment is None:
            paragraph.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        for run in paragraph.runs:
            set_run_font(run)

    output = ROOT / "docs" / "Project-Report.docx"
    output.parent.mkdir(parents=True, exist_ok=True)
    document.save(output)

    if pdf:
        with tempfile.TemporaryDirectory(prefix="marketflow-report-") as temp:
            temp_path = Path(temp)
            # Tahoma is a Microsoft font and may not be present on Linux; use a
            # metrics-compatible sans-serif fallback only for this generated PDF.
            pdf_document = Document(output)
            for style in pdf_document.styles:
                if hasattr(style, "font"):
                    style.font.name = "Liberation Sans"
            for paragraph in pdf_document.paragraphs:
                for run in paragraph.runs:
                    set_run_font(run, "Liberation Sans", 10)
            for section in pdf_document.sections:
                for paragraph in section.footer.paragraphs:
                    for run in paragraph.runs:
                        set_run_font(run, "Liberation Sans", 10)
            source = temp_path / output.name
            pdf_document.save(source)
            destination = ROOT / "docs"
            profile = temp_path / "lo-profile"
            subprocess.run(
                ["soffice", "-env:UserInstallation=" + profile.as_uri(), "--headless", "--convert-to", "pdf", "--outdir", str(destination), str(source)],
                check=True,
                timeout=120,
                stdout=subprocess.PIPE,
                stderr=subprocess.STDOUT,
                text=True,
            )
        pdf_path = ROOT / "docs" / "Project-Report.pdf"
        if not pdf_path.is_file() or pdf_path.stat().st_size < 10_000:
            raise RuntimeError("LibreOffice did not produce a valid report PDF.")
        print("PDF created:", pdf_path)
    print("DOCX created:", output)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--pdf", action="store_true", help="also create a PDF copy with LibreOffice")
    build(parser.parse_args().pdf)
