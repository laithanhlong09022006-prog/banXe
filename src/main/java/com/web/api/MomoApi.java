package com.web.api;
import com.web.config.Environment;
import com.web.constants.LogUtils;
import com.web.constants.RequestType;
import com.web.dto.PaymentDto;
import com.web.dto.ResponsePayment;
import com.web.entity.Cart;
import com.web.entity.Voucher;
import com.web.exception.MessageException;
import com.web.models.PaymentResponse;
import com.web.models.QueryStatusTransactionResponse;
import com.web.processor.CreateOrderMoMo;
import com.web.processor.QueryTransactionStatus;
import com.web.repository.CartRepository;
import com.web.repository.VoucherRepository;
import com.web.utils.UserUtils;
import com.web.vnpay.VNPayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class MomoApi {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserUtils userUtils;

    @Autowired
    private VNPayService vnPayService;

    @Autowired
    private VoucherRepository voucherRepository;

    @PostMapping("/urlpayment")
    public ResponsePayment getUrlPayment(@RequestBody PaymentDto paymentDto){
        Double totalAmount = 0D;
        List<Cart> carts = cartRepository.findByUser(userUtils.getUserWithAuthority().getId());

        for(Cart p : carts){
            if(p.getSize().getQuantity() < p.getQuantity()){
                throw new MessageException("Số lượng sản phẩm "+p.getSize().getProduct().getName()+" màu sắc: "+p.getSize().getName()+" chỉ còn "+p.getSize().getQuantity());
            }
            if(p.getSize().getQuantity() == 0 ){
                throw new MessageException("Số lượng sản phẩm "+p.getSize().getProduct().getName()+" màu sắc: "+p.getSize().getName()+" đã hết");
            }
            if(p.getQuantity() == 0 ){
                throw new MessageException("Số lượng sản phẩm "+p.getSize().getProduct().getName()+" màu sắc: "+p.getSize().getName()+" không được < 1");
            }

            totalAmount += p.getSize().getPrice() * p.getQuantity();
        }

        if(paymentDto.getVoucherCode() != null){
            Optional<Voucher> voucher = voucherRepository.findByCode(paymentDto.getVoucherCode());
            if(voucher.isPresent()){
                totalAmount -= voucher.get().getDiscount();
            }
        }
        Long td = Math.round(totalAmount);


        String orderId = String.valueOf(System.currentTimeMillis());
        String requestId = String.valueOf(System.currentTimeMillis());
        String url = vnPayService.createOrder(td.intValue(), orderId, paymentDto.getReturnUrl());
        ResponsePayment responsePayment = new ResponsePayment(url,orderId,requestId);
        return responsePayment;
    }


    @GetMapping("/checkPayment")
    public Integer checkPayment(@RequestParam("orderId") String orderId, @RequestParam("requestId") String requestId) throws Exception {
        Environment environment = Environment.selectEnv("dev");
        QueryStatusTransactionResponse queryStatusTransactionResponse = QueryTransactionStatus.process(environment, orderId, requestId);
        System.out.println("qqqq-----------------------------------------------------------"+queryStatusTransactionResponse.getMessage());
        if(queryStatusTransactionResponse.getResultCode() == 0){
            return 0;
        }
        return 1;
    }
}
