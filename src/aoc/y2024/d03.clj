(ns aoc.y2024.d03)

(defn part-1 [input]
  (->> input
       (re-seq #"mul\((\d+),(\d+)\)")
       (map (fn [[_ a b]] (* (Long/parseLong a)
                             (Long/parseLong b))))
       (reduce +)))

(defn part-2 [input]
  (->> input
       (re-seq #"mul\((\d+),(\d+)\)|do\(\)|don't\(\)")
       (reduce (fn [{:keys [enabled?] :as state} [command a b]]
                 (cond
                   (= command "do()")
                   (assoc state :enabled? true)

                   (= command "don't()")
                   (assoc state :enabled? false)

                   enabled?
                   (update state :sum + (* (Long/parseLong a)
                                           (Long/parseLong b)))

                   :else
                   state))
               {:enabled? true :sum 0})
       :sum))
