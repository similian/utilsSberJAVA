package com.sb.cm.ufs.cash.util.pprbCoul;

import com.sb.cm.ufs.cash.domain.pprb.model.SearchByClientRq;
import com.sb.cm.ufs.cash.domain.pprb.model.SearchByClientRs;
import com.sb.cm.ufs.cash.domain.pprb.model.Sorting;
import com.sb.cm.ufs.cash.domain.ufs.model.*;
import com.sb.cm.ufs.cash.enums.OrderFrontStatusFilter;
import com.sb.cm.ufs.cash.exception.SbertCashRuntimeException;
import com.sb.cm.ufs.cash.util.DateUtils;
import com.sb.cm.ufs.launcher.client.session.SessionDataProvider;
import com.sb.cm.ufs.platform.config.SupConfigService;
import com.sbt.audit.core.util.StringUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.keycloak.common.util.CollectionUtil;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.ANTIFROD_WAIT;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.CHEQUE;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.COMPLIANCE_ACCEPT_DELAYED;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.COMPLIANCE_WAIT;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.DRAFT;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.EORDER_SIGN_WAIT;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.EORDER_VALIDATE;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.ERROR;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.PAID;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.REFUSED;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.REFUSED_CLIENT;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.REFUSED_VISIBLE;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.RKO_ISSUE_WAIT;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.SIGNED_APP_CANCEL_PARTIALLY_CONTINUE;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.SIGNED_APP_CANCEL_PARTIALLY_STOP;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderStatus.SIGNED_PARTIALLY;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderSubStatus.PKO_CREATED;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderSubStatus.REFUSED_ANTIFRAUD;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderSubStatus.REFUSED_CASH_RESERVE_APP_OPERATION;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderSubStatus.REFUSED_CASH_RESERVE_APP_OPERATION_CURRENCY;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderSubStatus.REFUSED_CASH_RESERVE_APP_OPERATION_DEADLINE;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderSubStatus.REFUSED_CASH_RESERVE_APP_OPERATION_SUB_BRANCH_DATE;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderSubStatus.REFUSED_COMPLIANCE;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderSubStatus.RKO_CREATED;
import static com.sb.cm.ufs.cash.domain.ufs.model.OrderSubStatus.RKO_HOLD;
import static com.sb.cm.ufs.cash.enums.IntegrationSystem.ANTIFRAUD;
import static com.sb.cm.ufs.cash.service.order.impl.OrderServiceImpl.removeLeadingZero;
import static java.util.stream.Collectors.toList;

@Component
@AllArgsConstructor
public class PprbCoulUtils {
    private final SupConfigService supConfigService;
    private final SessionDataProvider sessionDataProvider;

    public SearchByClientRq buildOrderListRequest(GetImportOrdersListRq rq, String epkId, String rqUid) {
        SearchByClientRq searchByClientRq = new SearchByClientRq()
                .rows(rq.getRows()==null ? BigDecimal.TEN.add(BigDecimal.ONE) : rq.getRows().add(BigDecimal.ONE))
                .offset(Optional.ofNullable(rq.getOffset()).orElse(BigDecimal.ZERO))
                .organizationEpkId(epkId == null ? sessionDataProvider.getEksEpkId().toString() : epkId)
                .statuses(defineOrderStatusFilter(rq.getStatusFilter() != null ? rq.getStatusFilter().getValue(): OrderFrontStatusFilter.ALL.name()))
                .rqUid(rqUid)
                .filterDocNumber(null)
                .needAdditionalFields(true)
                .sorting(new Sorting()
                        .field(Sorting.FieldEnum.fromValue(rq.getSorting()!=null
                                && rq.getSorting().getField() != null
                                && rq.getSorting().getField().getValue() != null
                                ? rq.getSorting().getField().getValue(): Sorting.FieldEnum.CREATEDATE.getValue()))
                        .asc(rq.getSorting()!=null?rq.getSorting().getAsc():true));
        if (BooleanUtils.isFalse(supConfigService.isSubStatusForFilesOn())) {
            searchByClientRq
                    .docTypes(supConfigService.getDocTypesForOrdersList())
                    .importName(rq.getImportName())
                    .importNumber(rq.getImportNumber());
        }
        return searchByClientRq;
    }

    public SearchByClientRq buildOrderListRequest(GetOrdersRq rq, String epkId, String rqUid) {
        return new SearchByClientRq()
                .rows(rq.getRows().add(BigDecimal.ONE))
                .offset(rq.getOffset())
                .organizationEpkId(epkId == null ? sessionDataProvider.getEksEpkId().toString() : epkId)
                .statuses(defineOrderStatusFilter(rq.getStatusFilter().getValue()))
                .rqUid(rqUid)
                .filterDocNumber(StringUtils.defaultIfBlank(rq.getFilterDocNumber(), null))
                .needAdditionalFields(true)
                .sorting(new Sorting()
                        .field(Sorting.FieldEnum.fromValue(rq.getSorting().getField().getValue()))
                        .asc(rq.getSorting().getAsc()));

    }

    public GetOrdersRs buildOrderListResponse(SearchByClientRs rs, GetOrdersRq rq) {
        GetOrdersRs resultRs = new GetOrdersRs();
        boolean hasNextPage = rs.getOrders().size() > rq.getRows().intValue();
        resultRs.setHasNextPage(hasNextPage);
        // Перевод ЕЧеков с ограничением количества
        var orders = getOrderList(rs).stream().limit(rq.getRows().longValue()).toList();
        resultRs.setOrders(orders);
        resultRs.setStatus(new Status().statusCode(0).statusDesc("SUCCESS"));
        return resultRs;
    }

    public GetOrdersRs buildOrderListResponse(SearchByClientRs rs, GetImportOrdersListRq rq) {
        GetOrdersRs resultRs = new GetOrdersRs();
        boolean hasNextPage = rq.getRows() == null ? rs.getOrders().size() > BigDecimal.TEN.intValue() : rs.getOrders().size() > rq.getRows().intValue();
        resultRs.setHasNextPage(hasNextPage);
        // Перевод ЕЧеков с ограничением количества
        var orders = getOrderList(rs).stream().limit( rq.getRows() == null
                ? BigDecimal.TEN.longValue()
                : rq.getRows().longValue()).toList();
        resultRs.setOrders(orders);
        resultRs.setStatus(new Status().statusCode(0).statusDesc("SUCCESS"));
        return resultRs;
    }

    private List<String> defineOrderStatusFilter(String orderFrontStatus) {
        if (OrderFrontStatusFilter.ALL.name().equals(orderFrontStatus)) {
            return supConfigService.getOrderStatusListForAllTab();
        } else if (OrderFrontStatusFilter.CREATED.name().equals(orderFrontStatus)) {
            return supConfigService.getOrderStatusListForSigningTab();
        } else if (OrderFrontStatusFilter.WAITING.name().equals(orderFrontStatus)) {
            return supConfigService.getOrderStatusListForShippedTab();
        } else if (OrderFrontStatusFilter.REJECTED.name().equals(orderFrontStatus)) {
            return supConfigService.getOrderStatusListForRefusedTab();
        } else if (OrderFrontStatusFilter.BANK_CHECK.name().equals(orderFrontStatus)) {
            return supConfigService.getOrderStatusListForBankValidationTab();
        } else if (OrderFrontStatusFilter.EXECUTED.name().equals(orderFrontStatus)) {
            return supConfigService.getOrderStatusListForPaidTab();
        } else {
            return new ArrayList<>();
        }
    }

    private List<OrderItem> getOrderList(SearchByClientRs rs) {
        List<OrderItem> list = new ArrayList<>();
        for (var order : rs.getOrders()) {
            OrderItem item = new OrderItem();
            item.setAmount(order.getDocSum().toString());
            item.setCreationDate(DateUtils.formatJsonDateToString(DateUtils.parseIsoOffsetStringDate(order.getCreateDate())));
            item.setReceiveDate(DateUtils.formatJsonDateToString(DateUtils.parseIsoOffsetStringDate(order.getReceiveDate())));
            item.setAccountNumber(Optional.ofNullable(order.getAccountNumber()).orElse(StringUtils.EMPTY));
            item.setFullName(Optional.ofNullable(order.getFullName()).orElse(StringUtils.EMPTY));
            item.setCurrency(order.getCurrency());
            item.setNumber(order.getDocNumber());
            item.setObjectId(order.getPerformedServiceId());
            item.setType(getOrderType(order.getDocType()));
            item.setFileName("");
            item.setPrfID("");
            item.setFileID("");
            item.setStatus(getOrderStatus(order.getStatus()));
            list.add(item);
            item.setHoldStatus(getHoldStatus(order.getStatus(), order.getSubStatus()));
        }
        return list;
    }

    public HoldStatus getHoldStatus(String status, String subStatus) {
        var statusList4holdCheck = supConfigService.getOrderStatusForHold();
        if (!statusList4holdCheck.contains(status)){
            return OrderSubStatus.RKO_HOLD.getValue().equals(subStatus) ?
                    HoldStatus.RKO_HOLD : HoldStatus.NO_RKO_HOLD;
        }
        return null;
    }

    private OrderType getOrderType(String docType) {
        return OrderType.fromValue(docType);
    }

    public static ImportFileStatus getImportFileStatus(String importFileStatus) {
        if (StringUtil.isBlank(importFileStatus)) {
            return null;
        } else {
            return switch (importFileStatus) {
                case "draft" -> ImportFileStatus.DRAFT;
                case "success" -> ImportFileStatus.SUCCESS;
                case "failRecords" -> ImportFileStatus.FAILRECORDS;
                case "error" -> ImportFileStatus.ERROR;
                case "modified" -> ImportFileStatus.MODIFIED;
                case "all" -> ImportFileStatus.ALL;
                default -> throw new SbertCashRuntimeException("Unexpected enum constant: " + importFileStatus);
            };
        }
    }

    public static OrderStatus getOrderStatus(String orderStatus) {
        if (StringUtil.isBlank(orderStatus)) {
            return null;
        }
        return switch (orderStatus) {
            case "draft" -> DRAFT;
            case "signed_partially" -> SIGNED_PARTIALLY;
            case "signed_app_cancel_partially_continue" -> SIGNED_APP_CANCEL_PARTIALLY_CONTINUE;
            case "signed_app_cancel_partially_stop" -> SIGNED_APP_CANCEL_PARTIALLY_STOP;
            case "cheque" -> CHEQUE;
            case "refused_visible" -> REFUSED_VISIBLE;
            case "refused_client" -> REFUSED_CLIENT;
            case "refused" -> REFUSED;
            case "compliance_wait" -> COMPLIANCE_WAIT;
            case "antifrod_wait" -> ANTIFROD_WAIT;
            case "paid" -> PAID;
            case "compliance_accept_delayed" -> COMPLIANCE_ACCEPT_DELAYED;
            case "rko_issue_wait" -> RKO_ISSUE_WAIT;
            case "error" -> ERROR;
            case "eOrder_validate" -> EORDER_VALIDATE;
            case "eOrder_sign_wait" -> EORDER_SIGN_WAIT;
            default -> throw new SbertCashRuntimeException("Unexpected enum constant: " + orderStatus);
        };
    }

    public static OrderSubStatus getOrderSubStatus(String orderSubStatus) {
        if (StringUtil.isBlank(orderSubStatus)) {
            return null;
        }
        return switch (orderSubStatus) {
            case "refused_Antifraud", "refused_antifraud" -> REFUSED_ANTIFRAUD;
            case "refused_Compliance", "refused_compliance" -> REFUSED_COMPLIANCE;
            case "refused_CashReserveAppOperation_SubBranchDate",
                 "refused_cash_reserve_app_operation_sub_branch_date" -> REFUSED_CASH_RESERVE_APP_OPERATION_SUB_BRANCH_DATE;
            case "refused_CashReserveAppOperation_Currency", "refused_cash_reserve_app_operation_currency" -> REFUSED_CASH_RESERVE_APP_OPERATION_CURRENCY;
            case "refused_CashReserveAppOperation_Deadline", "refused_cash_reserve_app_operation_deadline" -> REFUSED_CASH_RESERVE_APP_OPERATION_DEADLINE;
            case "refused_CashReserveAppOperation", "refused_cash_reserve_app_operation" -> REFUSED_CASH_RESERVE_APP_OPERATION;
            case "rko_created" -> RKO_CREATED;
            case "rko_hold" -> RKO_HOLD;
            case "pko_created" -> PKO_CREATED;
            default -> throw new SbertCashRuntimeException("Unexpected enum constant: " + orderSubStatus);
        };
    }

    public static String branchFullCode(String tb, String osb, String sb, String fullCode) {
        if (tb == null || osb == null || sb == null) {
            return fullCode;
        }
        return String.format("%s%s%s", removeLeadingZero(tb), osb, sb);
    }

    public GetImportOrdersListRs mapGetImportOrdersListRs(GetOrdersRs getOrdersRs, String importNumber, String importName) {
        return new GetImportOrdersListRs()
                .imports(getOrdersRs.getOrders()
                        .stream()
                        .map(order -> new ImportOrderFile()
                                .importName(importName)
                                .importNumber(importNumber)
                                .addImportOrdersItem(
                                        new ImportOrderFileImportOrdersInner(
                                                order.getNumber(),
                                                order.getCreationDate(),
                                                new BigDecimal(order.getAmount()),
                                                order.getCurrency(),
                                                order.getStatus()
                                        )
                                )
                        )
                        .collect(toList()));
    }
}
