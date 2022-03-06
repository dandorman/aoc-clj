(ns aoc.y2020.d09)

(defn valid? [[target & others]]
  (some
    identity
    (for [a others
          b others
          :when (= target (+ a b))]
      [a b])))

(defn part-1 [numbers preamble]
  (let [windows (partition (inc preamble) 1 numbers)]
    (->> windows
         (map reverse)
         (remove valid?)
         ffirst)))

(defn part-2 [numbers target]
  (let [numbers (->> numbers
                     (take-while (partial not= target))
                     (into []))
        contiguous (loop [start 0
                          end 0
                          sum 0]
                     (cond
                       (= sum target) (subvec numbers start end)
                       (< sum target) (recur start (inc end) (+ sum (nth numbers end)))
                       (> sum target) (recur (inc start) end (- sum (nth numbers start)))))
        [start end] (->> contiguous sort (into []) ((juxt first peek)))]
    (+ start end)))
