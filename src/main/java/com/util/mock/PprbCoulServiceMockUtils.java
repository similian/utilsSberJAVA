package com.sb.cm.ufs.cash.util.mock;

import com.sb.cm.ufs.cash.Constants;
import com.sb.cm.ufs.cash.domain.pprb.model.*;
import com.sb.cm.ufs.cash.domain.ufs.model.GetOrdersDigestRq;
import com.sb.cm.ufs.cash.domain.ufs.model.OrderSubStatus;
import com.sb.cm.ufs.cash.enums.IntegrationSystem;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
//import com.sb.cm.ufs.cash.domain.pprb.model.DivisionAddress;
//import com.sb.cm.ufs.cash.domain.pprb.model.DivisionInfo;
//import com.sb.cm.ufs.cash.domain.pprb.model.EocInfo;
//import com.sb.cm.ufs.cash.domain.pprb.model.GetDivisionsRq;
//import com.sb.cm.ufs.cash.domain.pprb.model.SearchProductsRq;
//import com.sb.cm.ufs.cash.domain.pprb.model.SearchProductsRs;
//import com.sb.cm.ufs.cash.domain.pprb.model.ServiceInfo;
//import com.sb.cm.ufs.cash.domain.pprb.model.ServiceList;
import com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus;
import com.sb.cm.ufs.cash.enums.OrderFrontStatusFilter;
import com.sb.cm.ufs.cash.util.pprbCoul.PprbCoulUtils;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.stream.IntStream;

import static com.sb.cm.ufs.cash.util.DateUtils.ISO_OFFSET_DATE_TIME_XXX;

public class PprbCoulServiceMockUtils {
    private static final Random RANDOM = new Random();
    public static final List<OrderStatus> ORDER_STATUSES = Arrays.stream(OrderStatus.values()).filter(os -> os != OrderStatus.ALL).toList();
    public static final List<OrderFrontStatusFilter> IMPORT_FILE_STATUSES = Arrays.stream(OrderFrontStatusFilter.values())
            .filter(os -> os != OrderFrontStatusFilter.ALL).toList();

    public static SearchProductsRs getAccountsMock(SearchProductsRq rq, int statusResponse) {


        var account1 = new AccountInfoSP("40116810838000000027");
        account1.bik("044525225");
        account1.branch("9038");
        account1.terrBank("038");
        account1.subbranch("01759");
        account1.purposeName("AccountCheck");
        account1.targetBank("МОСКОВСКИЙ БАНК ПАО СБЕРБАНК Г.МОСКВА");
        account1.setAccountAvailableResidue(new BigDecimal("2000000.00"));
        account1.setCurrency("RUB");

        var account2 = new AccountInfoSP("40702810538000035238");
        account2.bik("044525225");
        account2.branch("9038");
        account2.terrBank("038");
        account2.subbranch("01840");
        account2.purposeName("CheckingAccount");
        account2.setAccountAvailableResidue(new BigDecimal("1000000.00"));
        account2.setTargetBank("МОСКОВСКИЙ БАНК ПАО СБЕРБАНК Г.МОСКВА");
        account2.setCurrency("RUB");

        var account3 = new AccountInfoSP("40702810538000035248");
        account3.bik("044525225");
        account3.branch("9038");
        account3.terrBank("038");
        account3.subbranch("01840");
        account3.purposeName("Расчетный счет");
        account3.setTargetBank("МОСКОВСКИЙ БАНК ПАО СБЕРБАНК Г.МОСКВА");
        account3.setCurrency("RUB");

        var account4 = new AccountInfoSP("40702810538000035258");
        account4.bik("044525225");
        account4.branch("9038");
        account4.terrBank("038");
        account4.subbranch("01840");
        account4.purposeName("Расчетный счет");
        account4.setAccountAvailableResidue(BigDecimal.ZERO);
        account4.setTargetBank("МОСКОВСКИЙ БАНК ПАО СБЕРБАНК Г.МОСКВА");
        account4.setCurrency("RUB");

        var account5 = new AccountInfoSP("40702810538000035268");
        account5.bik("044525225");
        account5.branch("9038");
        account5.terrBank("038");
        account5.subbranch("01840");
        account5.purposeName("CheckingAccount");
        account5.setAccountAvailableResidue(new BigDecimal("-1000000.00"));
        account5.setTargetBank("МОСКОВСКИЙ БАНК ПАО СБЕРБАНК Г.МОСКВА");
        account5.setCurrency("RUB");

        var account6 = new AccountInfoSP("40702810538000035168");
        account6.bik("044525225");
        account6.branch("9038");
        account6.terrBank("038");
        account6.subbranch("01840");
        account6.purposeName("Расчетный счет");
        account6.setTargetBank("МОСКОВСКИЙ БАНК ПАО СБЕРБАНК Г.МОСКВА");
        account6.setCurrency("RUB");

        var account7 = new AccountInfoSP("40702810538000035368");
        account7.bik("044525225");
        account7.branch("9038");
        account7.terrBank("038");
        account7.subbranch("01840");
        account7.purposeName("Расчетный счет");
        account7.setTargetBank("МОСКОВСКИЙ БАНК ПАО СБЕРБАНК Г.МОСКВА");
        account7.setCurrency("RUB");

        return new SearchProductsRs(
                UUID.randomUUID().toString(),
                OffsetDateTime.now(),
                Constants.SBERT,
                IntegrationSystem.PPRB.getSystemName(),
                new Status(statusResponse)).accountInfo(List.of(account1, account2, account3, account4, account5, account6, account7));
    }

    public static List<DivisionInfo> getDivisionInfos(GetDivisionsRq rq) {
        var divisionInfo1 = new DivisionInfo()
                .osbCode("9038")
                .tbCode("038")
                .vspCode("01840")
                .fullName("BANK of RUSSIA")
                .fullCode("38903801840")
                .divisionAddress(new DivisionAddress().fullAddress("Somewhere on the earth").city("Moscow").apartment("117s"));
        return List.of(divisionInfo1);
    }

    public static List<AgreementDetails> getAgreementDetails(int i) {
        List<AgreementDetails> agreementDetails = new ArrayList<>();

        IntStream.range(0, i).forEach(j -> agreementDetails.add(new AgreementDetails()
                .agreementId("aaabb-aaaa-bbbb-aaa" + j)
                .agreementNumber("10010010" + j)
                .ink("10010010" + j)
                .serviceInfo(new ServiceInfo().eocInfo(new EocInfo("9038038018" + j)
                        .terrBank("038")
                        .branch("0184" + j)
                        .subbranch("0122" + j)
                        .addEocScheduleItem((new EocSchedule("MON").beginTime("08:00").endTime("16:00")))
                        .addEocScheduleItem((new EocSchedule("TUE").beginTime("08:00").endTime("16:00")))
                        .addEocScheduleItem((new EocSchedule("WED").beginTime("08:00").endTime("16:00")))
                        .addHolidayScheduleItem(new HolidaySchedule().date("5.06.2025").beginTime("08:00").endTime("16:00"))
                        .eocAddress(new EocAddress("Область, город, улица, дом, квартира" + j))
                        .fullName("Доп Соглашение " + j)))));

        return agreementDetails;
    }

    public static List<DetailsList> getDetailsList(int i) {
        List<DetailsList> contracts = new ArrayList<>();

        IntStream.range(0, i).forEach(j -> contracts.add(new DetailsList()
                .contractId("751912267581246668" + j)
                .legacyContractId("10010010" + j)
                .contractDateBegin(OffsetDateTime.now())
                .accountNumber("40702810538000035238" + j)
                .addServiceListItem(new ServiceList("Service Name" + j)
                        .addressFull("Полный адрес, город, улица, номер дома")
                        .serviceName("DELIV")
                        .objectCashCenter("38903801840")
                        .inc("90540751912224202076979")
                        .objectId("90540751912224202076979" + j)
                        .objectName("Name ")
                        .addTimeTableListItem(new TimeTableList()
                                .timeFrom("10:00")
                                .timeTo("17:00")
                                .dayType("MON"))
                        .addTimeTableListItem(new TimeTableList()
                                .timeFrom("10:00")
                                .timeTo("18:00")
                                .dayType("TUE"))
                        .addTimeTableListItem(new TimeTableList()
                                .timeFrom("10:00")
                                .timeTo("18:00")
                                .dayType("WED"))
                        .addTimeTableListItem(new TimeTableList()
                                .timeFrom("10:00")
                                .timeTo("18:00")
                                .dayType("THU"))
                        .addTimeTableListItem(new TimeTableList()
                                .timeFrom("10:00")
                                .timeTo("18:00")
                                .dayType("FRI"))
                )));

        return contracts;
    }

    public static GetImportFileRepresentativesInfoRs getRepresentativesFromfile(int i) {
        var rs = new GetImportFileRepresentativesInfoRs(
                UUID.randomUUID().toString(),
                OffsetDateTime.now(),
                Constants.SBERT,
                IntegrationSystem.PPRB.getSystemName(),
                new Status(0));
        rs.representativesImportFile(new RepresentativesImportFile()
                .objectId("111101")
                .totalCount("1")
                .verifiedCount("1")
                .createDate(OffsetDateTime.now())
                .fileStatus(ImportFileStatus.SUCCESS));
        IntStream.range(0, i).forEach(j -> rs.getRepresentativesImportFile()
                .addRepresentativesItem(new Representative()
                        .firstName("Ivanov")
                        .lastName("Ivan")
                        .middleName("Jovanovich")
                        .pprbID("323")
                        .birthDate(LocalDate.now())
                        .documentSeries("22 22")
                        .documentNumber("111111")
                        .documentIssueWhoImport("Who")
                        .documentIssueDateImport(LocalDate.of(1991, 9, 9))));
        return rs;
    }

    public static ImportsSearchByClientRs getImportsSearchByClientRs(ImportsSearchByClientRq rq, int count) {
        ImportsSearchByClientRs importsSearchByClientRs = new ImportsSearchByClientRs(
                UUID.randomUUID().toString(),
                OffsetDateTime.now(),
                Constants.SBERT,
                IntegrationSystem.PPRB.getSystemName(),
                new Status(0));
//        if (!rq.getOrganizationEpkId().equals("1928778248252763613")) {
//            count = 0;
//        }
        IntStream.range(0, count).forEach(j -> importsSearchByClientRs.addImportsItem(
                new ImportsSearchByClientInner(
                        "11111" + j,
                        "Импорт номер " + j,
                        "2024-03-13T14:22:19.550+00:00", BigDecimal.valueOf(10000 + j, 2),
                        IMPORT_FILE_STATUSES.get(RANDOM.nextInt(IMPORT_FILE_STATUSES.size())).toString(), String.valueOf(j))
        ));

        return importsSearchByClientRs;
    }

    public static GetOrdersInFileRs getOrdersInFile(GetOrdersInFileRq rq) {
        var rows = rq.getRows() == null || rq.getRows().intValue() == 0 ? RandomUtils.nextInt(30, 100) : rq.getRows().intValue();
        var imports = List.of(
                new DetailedInfoImportRs("111110", "Импорт номер 1").importOrder(genImportOrders("1", rows / 2))
                , new DetailedInfoImportRs("111111", "Импорт номер  2").importOrder(genImportOrders("2", rows - rows / 2))
        );
        GetOrdersInFileRs rs = new GetOrdersInFileRs(imports,
                UUID.randomUUID().toString(),
                OffsetDateTime.now(),
                Constants.SBERT,
                IntegrationSystem.PPRB.getSystemName(),
                new Status(0)
        );
        return rs;
    }

    public static GetDetailedInfoRs getGetDetailedInfoRs(GetDetailedInfoRq rq) {
        var rows = rq.getRows() == null || rq.getRows().intValue() == 0 ? RandomUtils.nextInt(30, 100) : rq.getRows().intValue();
        var imports = List.of(
                new DetailedInfoImportRs("111110", "Импорт номер 1").importOrder(genImportOrders("1", rows / 2))
                , new DetailedInfoImportRs("111111", "Импорт номер  2").importOrder(genImportOrders("2", rows - rows / 2))
        );
        GetDetailedInfoRs rs = new GetDetailedInfoRs(imports,
                UUID.randomUUID().toString(),
                OffsetDateTime.now(),
                Constants.SBERT,
                IntegrationSystem.PPRB.getSystemName(),
                new Status(0)
        );
        return rs;
    }

    private static List<DetailedInfoImportRsImportOrderInner> genImportOrders(String predicate, int count) {
        List<DetailedInfoImportRsImportOrderInner> importOrders = new ArrayList<>();
        var subStatus = OrderSubStatus.values()[RANDOM.nextInt(0, OrderSubStatus.values().length - 1)];
        IntStream.range(0, count).forEach(j -> importOrders.add(new DetailedInfoImportRsImportOrderInner(
                predicate + "11111" + j,
                predicate + "11111-111" + j,
                "CASH_WITHDRAWAL",
                predicate + "1" + j,
                OffsetDateTime.now().format(DateTimeFormatter.ofPattern(ISO_OFFSET_DATE_TIME_XXX)),
                OffsetDateTime.now().plusDays(7L).format(DateTimeFormatter.ofPattern(ISO_OFFSET_DATE_TIME_XXX)),
                BigDecimal.valueOf(10000 + j, 2),
                "RUB",
                ORDER_STATUSES.get(RANDOM.nextInt(ORDER_STATUSES.size())).getValue())
                .accountNumber("40702810538000035238")
                .fullName("Ивановски Петр Степанович")
                .holdStatus(getFinalHoldStatus(j))
                .subStatus(subStatus.getValue())
        ));
        return importOrders;
    }

    private static String getFinalHoldStatus(int count) {
        String holdStatus = StringUtils.EMPTY;
        if (count % 2 == 0) {
            holdStatus = "rko_hold";
        } else if (count % 3 == 0) {
            holdStatus = "no_rko_hold";
        }
        return holdStatus;
    }

    public static GetImportFilesWithOrdersPprbRs getImportFilesWithOrders(GetImportFilesWithOrdersPprbRq rq, int i) {
        GetImportFilesWithOrdersPprbRs rs = new GetImportFilesWithOrdersPprbRs(
                UUID.randomUUID().toString(),
                OffsetDateTime.now(),
                Constants.SBERT,
                IntegrationSystem.PPRB.getSystemName(),
                new Status(0));
        IntStream.range(0, i).forEach(j -> rs.addImportsItem(
                new Imports(
                        "11111" + j, "Импорт номер " + j)
                        .statuses(new ImportStatus("PARTLY_EXECUTED")
                                .refusedBank(j)
                                .refusedClient(j+2)
                                .waitingSign(j)
                        ).createDate("2025-09-13T14:22:19.550+00:00")
                        .totalOrder(String.valueOf(j+2+j+j))
                        .docSum(BigDecimal.valueOf(10000 + j, 2))

//                        IMPORT_FILE_STATUSES.get(RANDOM.nextInt(IMPORT_FILE_STATUSES.size())).toString(),
        ));
        return rs.imports(sortedImports(rs.getImports(), rq.getSorting()));
    }

    private static List<Imports> sortedImports(List<Imports> imports, Sorting sorting) {
        if (sorting != null) {
            return imports.stream().sorted((i1, i2) -> {
                var asc = sorting.getAsc();

                switch (sorting.getField()) {
                    case CREATEDATE -> {
                        return asc ? i1.getCreateDate().compareTo(i2.getCreateDate())
                                : i2.getCreateDate().compareTo(i1.getCreateDate());
                    }
                    case AMOUNT -> {
                        return asc ? i1.getDocSum().compareTo(i2.getDocSum())
                                : i2.getDocSum().compareTo(i1.getDocSum());
                    }
                    case ALL -> {
                        return asc ?
                                i1.getImportNumber().compareTo(i2.getImportNumber())
                                : i2.getImportNumber().compareTo(i1.getImportNumber());
                    }
                    default -> {
                        return asc ?
                                i1.getImportName().compareTo(i2.getImportName())
                                : i2.getImportName().compareTo(i1.getImportName());
                    }
                }
            }).toList();
        }
        return imports;
    }
}
