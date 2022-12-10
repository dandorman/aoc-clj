(ns aoc.y2022.d06)

(defn part [n input]
  (->> input
       (partition n 1)
       (take-while (comp (partial not= n) count set))
       count
       (+ n)))

(def part-1 (partial part 4))

(def part-2 (partial part 14))
