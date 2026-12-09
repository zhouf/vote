package main

import (
	"encoding/json"
	"flag"
	"fmt"
	"log"
	"net"
	"net/http"
	"strconv"
	"strings"
	"time"
)

// 与原 JSP 应用保持一致：1/赞成、2/反对、3/弃权
const (
	optionAgree   = "赞成"
	optionOppose  = "反对"
	optionAbstain = "弃权"
)

// 全局内存仓库，对应原应用的 HSQLDB 内存数据库（进程退出即清空）
var store = NewStore()

// clientIP 优先取代理头，否则使用 TCP 对端地址（去掉端口）。
func clientIP(r *http.Request) string {
	if forwarded := r.Header.Get("X-Forwarded-For"); forwarded != "" {
		return strings.TrimSpace(strings.Split(forwarded, ",")[0])
	}
	if realIP := r.Header.Get("X-Real-IP"); realIP != "" {
		return strings.TrimSpace(realIP)
	}
	host, _, err := net.SplitHostPort(r.RemoteAddr)
	if err != nil {
		return r.RemoteAddr
	}
	return host
}

// accessLog 记录每次接口访问的时间、客户端 IP 和请求路径。
func accessLog(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		log.Printf("[%s] 客户端IP=%s 请求接口=%s 方法=%s",
			time.Now().Format("2006-01-02 15:04:05"), clientIP(r), r.URL.Path, r.Method)
		next.ServeHTTP(w, r)
	})
}

// normalizeVote 把客户端传来的 r 参数规范化为选项名称。
// 返回值保留原 Servlet 的约定：合法 -> 1（模拟 executeUpdate 的影响行数），非法 -> -1。
func normalizeVote(raw string) (string, int) {
	switch raw {
	case "1", optionAgree:
		return optionAgree, 1
	case "2", optionOppose:
		return optionOppose, 1
	case "3", optionAbstain:
		return optionAbstain, 1
	default:
		return "", -1
	}
}

// getVote 对应原来的 GetVote.java：GET 和 POST 都接受，参数 r 可来自查询串或表单。
// 响应保持原样：纯文本 "vote finished!" + 返回值，不加换行。
func getVote(w http.ResponseWriter, r *http.Request) {
	_ = r.ParseForm()
	raw := r.FormValue("r")

	retVal := 0
	if raw != "" {
		label, code := normalizeVote(raw)
		retVal = code
		if code == 1 {
			store.Vote(label)
			log.Printf("vote: %s", label)
		} else {
			log.Printf("非法的 voteStr 值: %s", raw)
		}
	}

	w.Header().Set("Content-Type", "text/plain; charset=utf-8")
	fmt.Fprint(w, "vote finished!"+strconv.Itoa(retVal))
}

type resultItem struct {
	Label string `json:"label"`
	Count int64  `json:"count"`
}

type statsResponse struct {
	Total   int64        `json:"total"`
	Results []resultItem `json:"results"`
}

// getResults 查看接口：返回各选项的票数汇总（对应原 index.jsp 的统计结果）。
func getResults(w http.ResponseWriter, _ *http.Request) {
	w.Header().Set("Content-Type", "application/json; charset=utf-8")
	if err := json.NewEncoder(w).Encode(store.Snapshot()); err != nil {
		log.Printf("写入 JSON 响应失败: %v", err)
	}
}

func main() {
	port := flag.Int("port", 8080, "HTTP 服务监听端口")
	flag.Parse()

	// 日志时间由访问日志自己格式化，关闭 log 默认的日期时间前缀以免重复
	log.SetFlags(0)

	mux := http.NewServeMux()
	mux.HandleFunc("/GetVote", getVote)
	mux.HandleFunc("/GetResults", getResults)

	srv := &http.Server{
		Addr:              fmt.Sprintf(":%d", *port),
		Handler:           accessLog(mux),
		ReadHeaderTimeout: 5 * time.Second,
	}

	log.Printf("[%s] votesrv 已启动，监听 %s；接口: /GetVote (投票), /GetResults (查看统计)",
		time.Now().Format("2006-01-02 15:04:05"), srv.Addr)
	log.Fatal(srv.ListenAndServe())
}
