package com.sky.gateway.filters;

import cn.hutool.core.text.AntPathMatcher;
import cn.hutool.core.util.StrUtil;
import com.sky.constant.JwtClaimsConstant;
import com.sky.gateway.config.AuthProperties;
import com.sky.properties.JwtProperties;
import com.sky.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtProperties jwtProperties;
    private final AuthProperties authProperties;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 第 1 步：拿到请求对象和请求路径
        // 提示：ServerHttpRequest request = exchange.getRequest();
        //      String path = request.getPath().toString();
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().toString();

        // TODO 1：判断当前请求是管理端(/admin/)还是用户端(/user/)
        // 规则：如果既不是 /admin/ 开头、也不是 /user/ 开头，或者命中白名单 isExclude(path)，就直接放行：return chain.filter(exchange);
        // 提示：path.startsWith("/admin/")、path.startsWith("/user/")
        boolean isAdmin = path.startsWith("/admin/");
        boolean isUser = path.startsWith("/user/");
        if ((!isAdmin && !isUser) || isExclude(path)) {
            return chain.filter(exchange);
        }


        // TODO 2：根据 isAdmin（三元运算符 ? :）分别取出对应端的 3 个信息：
        // - headerName：请求头名字 -> jwtProperties.getAdminTokenName() / getUserTokenName()
        // - secretKey ：验签密钥   -> jwtProperties.getAdminSecretKey() / getUserSecretKey()
        // - claimKey  ：载荷里的ID键名 -> JwtClaimsConstant.EMP_ID / JwtClaimsConstant.USER_ID
        String headerName = isAdmin ? jwtProperties.getAdminTokenName() : jwtProperties.getUserTokenName();
        String secretKey = isAdmin ? jwtProperties.getAdminSecretKey() : jwtProperties.getUserSecretKey();
        String claimKey = isAdmin ? JwtClaimsConstant.EMP_ID : JwtClaimsConstant.USER_ID;

        // TODO 3：从请求头取出 token 并校验 JWT
        // 步骤：
        //   a) String token = request.getHeaders().getFirst(headerName);
        //   b) 用 StrUtil.isBlank(token) 判断为空时直接拦截：return unauthorized(exchange);
        //   c) 在 try-catch(Exception e) 中调用 JwtUtil.parseJWT(secretKey, token) 拿到 Claims，
        //      再取出 userInfo = claims.get(claimKey).toString();
        //      catch 里校验失败同样返回 unauthorized(exchange);
        String token = request.getHeaders().getFirst(headerName);
        if (StrUtil.isBlank(token)) {
            return unauthorized(exchange);
        }
        String userInfo;
        try {
            Claims claims = JwtUtil.parseJWT(secretKey, token);
            userInfo = claims.get(claimKey).toString();
        } catch (Exception e) {
            return unauthorized(exchange);
        }

        // TODO 4：把解析出来的 userInfo 写入请求头 "user-info" 透传给下游，再放行
        // 格式提示（不用背，照着结构填变量即可）：
        // ServerWebExchange swe = exchange.mutate()
        //         .request(builder -> builder.headers(h -> h.set("user-info", userInfo)))
        //         .build();
        // return chain.filter(swe);
        ServerWebExchange swe = exchange.mutate()
                .request(builder -> builder.headers(h -> h.set("user-info", userInfo)))
                .build();
        return chain.filter(swe);
    }

    private boolean isExclude(String path) {
        List<String> excludePaths = authProperties.getExcludePaths();
        if (excludePaths == null) {
            return false;
        }
        return excludePaths.stream().anyMatch(p -> antPathMatcher.match(p, path));
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setRawStatusCode(401);
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return 0;
    }
}