package com.yelink.dfscommon.common.excel;

import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.util.HashMap;
import java.util.Map;


/**
 * rgb表头
 * @author idea
 */
@Slf4j
public class HeaderRgbHandler implements CellWriteHandler {

    /** 目标 RGB */
    private static final byte[] RGB = new byte[]{(byte) 0x6C, (byte) 0x8F, (byte) 0xE1};
    private final Map<Workbook, CellStyle> cache = new HashMap<>();
    private final short FONT_SIZE = 12;

    @Override
    public void afterCellDispose(CellWriteHandlerContext context) {
        // 只处理表头
        if (!Boolean.TRUE.equals(context.getHead())) {
            return;
        }
        Workbook wb = context.getWriteWorkbookHolder().getWorkbook();
        CellStyle style = cache.computeIfAbsent(wb, this::createStyle);
        if(style == null) {
            return;
        }
        context.getCell().setCellStyle(style);
        context.getFirstCellData().setWriteCellStyle(null);
    }


    /**
     * 创建针对不同 Workbook 的样式
     */
    private CellStyle createStyle(Workbook wb) {
        if (wb instanceof SXSSFWorkbook) {
            // SXSSF 内部仍用 XSSF
            SXSSFWorkbook sxssf = (SXSSFWorkbook)wb;
            return buildXssf(sxssf.getXSSFWorkbook());
        }
        if (wb instanceof XSSFWorkbook) {
            XSSFWorkbook xssf = (XSSFWorkbook)wb;
            return buildXssf(xssf);
        }
        // xls：调色板近似
        if (wb instanceof HSSFWorkbook) {
            HSSFWorkbook hssf = (HSSFWorkbook)wb;
            return buildHssf(hssf);
        }
        log.warn("未知 Workbook 类型: {}", wb.getClass());
        return null;
    }

    /**
     * XSSF / SXSSF 精确 RGB
     */
    private CellStyle buildXssf(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(RGB, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        XSSFFont font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontHeightInPoints(FONT_SIZE);
        style.setFont(font);

        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);
        return style;
    }

    /**
     * HSSF 调色板近似
     */
    private CellStyle buildHssf(HSSFWorkbook wb) {
        HSSFPalette palette = wb.getCustomPalette();
        HSSFColor near = palette.findSimilarColor(0x6C, 0x8F, 0xE1);
        short idx = near.getIndex();

        HSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(idx);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        HSSFFont font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontHeightInPoints(FONT_SIZE);
        style.setFont(font);

        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);
        return style;
    }

}
