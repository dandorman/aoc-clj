(ns aoc.y2020.d15)

(defn nth-spoken [nums n]
  (let [turns (into {} (map-indexed (fn [i n] [n (inc i)]) (butlast nums)))]
    (->> {:nums nums :turns turns}
         (iterate (fn [{:keys [nums turns] :as state}]
                    (let [last-spoken (peek nums)]
                      (if-let [last-turn (get turns last-spoken)]
                        (let [next-spoken (- (count nums) last-turn)]
                          (-> state
                              (update :nums conj next-spoken)
                              (assoc-in [:turns last-spoken] (count nums))))
                        (-> state
                            (update :nums conj 0)
                            (assoc-in [:turns last-spoken] (count nums)))))))
         (drop (- n (count nums)))
         first
         :nums
         peek)))
