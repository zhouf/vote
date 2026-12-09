package main

import "sync"

// MemStore 是进程内的投票仓库，对应原应用的内存表 VOTES 和 OPTIONS。
// 不持久化，服务重启后数据清零。
type MemStore struct {
	mu     sync.RWMutex
	counts map[string]int64
	total  int64
}

// optionLabels 对应 init.sql 中预置的三个选项。
var optionLabels = []string{optionAgree, optionOppose, optionAbstain}

func NewStore() *MemStore {
	counts := make(map[string]int64, len(optionLabels))
	for _, label := range optionLabels {
		counts[label] = 0
	}
	return &MemStore{counts: counts}
}

// Vote 记录一票，返回 1 模拟 JDBC executeUpdate 的影响行数。
func (s *MemStore) Vote(label string) int {
	s.mu.Lock()
	defer s.mu.Unlock()
	s.counts[label]++
	s.total++
	return 1
}

// Snapshot 返回当前统计快照；无票的选项也会以 0 列出，方便页面/客户端展示。
func (s *MemStore) Snapshot() statsResponse {
	s.mu.RLock()
	defer s.mu.RUnlock()

	results := make([]resultItem, 0, len(optionLabels))
	for _, label := range optionLabels {
		results = append(results, resultItem{Label: label, Count: s.counts[label]})
	}
	return statsResponse{Total: s.total, Results: results}
}
