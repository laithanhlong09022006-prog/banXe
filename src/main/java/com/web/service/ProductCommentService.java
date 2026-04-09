package com.web.service;

import com.web.dto.CommentRequest;
import com.web.entity.ProductComment;
import com.web.entity.ProductCommentImage;
import com.web.entity.User;
import com.web.exception.MessageException;
import com.web.repository.InvoiceDetailRepository;
import com.web.repository.ProductCommentImageRepository;
import com.web.repository.ProductCommentRepository;
import com.web.utils.Contains;
import com.web.utils.MailService;
import com.web.utils.UserUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Optional;

@Component
public class ProductCommentService {

    @Autowired
    private ProductCommentRepository productCommentRepository;


    @Autowired
    private ProductCommentImageRepository productCommentImageRepository;

    @Autowired
    private UserUtils userUtils;

    @Autowired
    private InvoiceDetailRepository invoiceDetailRepository;

    @Autowired
    private MailService mailService;

    
    public ProductComment create(CommentRequest commentRequest) {
        if(invoiceDetailRepository.findByUserAndProductId(userUtils.getUserWithAuthority().getId(), commentRequest.getProduct().getId()).size() == 0){
            throw new MessageException("Bạn chưa mua sản phẩm này, không thể bình luận sản phẩm");
        }
        ProductComment productComment = new ProductComment();
        productComment.setContent(commentRequest.getContent());
        productComment.setProduct(commentRequest.getProduct());
        productComment.setStar(commentRequest.getStar());
        productComment.setCreatedDate(new Date(System.currentTimeMillis()));
        productComment.setCreatedTime(new Time(System.currentTimeMillis()));
        productComment.setUser(userUtils.getUserWithAuthority());
        ProductComment result = productCommentRepository.save(productComment);
        for(String s : commentRequest.getListLink()){
            ProductCommentImage image = new ProductCommentImage();
            image.setProductComment(result);
            image.setLinkImage(s);
            productCommentImageRepository.save(image);
        }
        return result;
    }

    
    public void delete(Long id) {
        if(id == null){
            throw new MessageException("id require");
        }
        Optional<ProductComment> optional = productCommentRepository.findById(id);
        if(optional.isEmpty()){
            throw new MessageException("comment not found");
        }
        User user = userUtils.getUserWithAuthority();
        if(user.getAuthorities().getName().equals(Contains.ROLE_ADMIN) || user.getAuthorities().getName().equals(Contains.ROLE_USER)){
            productCommentRepository.deleteById(id);
            return;
        }
        if(optional.get().getUser().getId() != userUtils.getUserWithAuthority().getId()){
            throw new MessageException("access denied");
        }
        productCommentRepository.deleteById(id);
    }

    

    public List<ProductComment> findByProductId(Long productId) {
        List<ProductComment> list = productCommentRepository.findByProductId(productId);
        User user = userUtils.getUserWithAuthority();
        if(user != null){
            for(ProductComment p : list){
                if(p.getUser().getId() == user.getId()){
                    p.setIsMyComment(true);
                }
                if(user.getAuthorities().getName().equals(Contains.ROLE_ADMIN) || user.getAuthorities().getName().equals(Contains.ROLE_USER)){
                    p.setIsMyComment(true);
                }
            }
        }
        return list;
    }

    public void replay(ProductComment productComment) {
        ProductComment p = productCommentRepository.findById(productComment.getId()).get();
        p.setReplayComment(productComment.getReplayComment());
        productCommentRepository.save(p);
        String content =
                "<div style='font-family: Arial, sans-serif; color:#333; line-height:1.6'>" +
                        "  <h2 style='color:#2c7be5'>Phản hồi bình luận của bạn</h2>" +
                        "  <p>Xin chào <strong>" + p.getUser().getFullName() + "</strong>,</p>" +
                        "  <p>Cảm ơn bạn đã để lại bình luận cho sản phẩm của chúng tôi.</p>" +
                        "  <div style='margin:16px 0; padding:12px; background:#f8f9fa; border-left:4px solid #2c7be5'>" +
                        "    <strong>Phản hồi từ shop:</strong><br/>" +
                        "    <span>" + p.getReplayComment() + "</span>" +
                        "  </div>" +
                        "  <p>Nếu bạn còn bất kỳ thắc mắc nào, đừng ngần ngại phản hồi lại email này nhé.</p>" +
                        "  <p style='margin-top:24px'>Trân trọng,<br/><strong>Đội ngũ hỗ trợ</strong></p>" +
                        "  <hr style='margin-top:24px'/>" +
                        "  <small style='color:#777'>Đây là email tự động, vui lòng không trả lời trực tiếp.</small>" +
                        "</div>";
        mailService.sendEmail(p.getUser().getEmail(), "Phản hồi bình luận",content,false, true);
    }
}
