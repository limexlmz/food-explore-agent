package com.zlm.foodexploreagent.tools;

import cn.hutool.core.io.FileUtil;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.zlm.foodexploreagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;

/**
 * PDF 生成工具
 */
public class PDFGenerationTool {

    @Tool(description = "Generate a PDF file with given content", returnDirect = false)
    public String generatePDF(
            @ToolParam(description = "Name of the file to save the generated PDF") String fileName,
            @ToolParam(description = "Content to be included in the PDF") String content) {
        String fileDir = FileConstant.FILE_SAVE_DIR + "/pdf";
        String filePath = fileDir + "/" + fileName;
        try {
            FileUtil.mkdir(fileDir);
            
            try (PdfWriter writer = new PdfWriter(filePath);
                 PdfDocument pdf = new PdfDocument(writer);
                 Document document = new Document(pdf)) {
                
                PdfFont font = null;
                try {
                    font = PdfFontFactory.createFont("STSongStd-Light", "UniGB-UCS2-H");
                } catch (Exception e1) {
                    try {
                        font = PdfFontFactory.createFont("STSong-Light", "UniGB-UCS2-H");
                    } catch (Exception e2) {
                        try {
                            font = PdfFontFactory.createFont("HeiseiMin-W3", "UniJIS-UCS2-H");
                        } catch (Exception e3) {
                            font = PdfFontFactory.createFont("Helvetica", "WinAnsi");
                        }
                    }
                }
                
                document.setFont(font);
                
                String[] lines = content.split("\n");
                for (String line : lines) {
                    if (line.trim().isEmpty()) {
                        document.add(new Paragraph("\n"));
                    } else {
                        Paragraph paragraph = new Paragraph(line);
                        document.add(paragraph);
                    }
                }
            }
            return "PDF生成成功，保存路径: " + filePath;
        } catch (IOException e) {
            return "PDF生成出错: " + e.getMessage();
        }
    }
}
