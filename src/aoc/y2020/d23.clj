(ns aoc.y2020.d23)

(defn destination [picked-up max-n n]
  (cond
    (< n 1) (recur picked-up max-n max-n)
    (picked-up n) (recur picked-up max-n (dec n))
    :else n))

(defn remove-after [ring cup]
  (-> ring
      (assoc cup (ring (ring cup)))
      (dissoc (ring cup))))

(defn insert-after [ring cup new-cup]
  (-> ring
      (assoc cup new-cup)
      (assoc new-cup (ring cup))))

(defn move [{:keys [current ring size] :as state}]
  (let [[picked-up ring] (->> ['() ring]
                              (iterate (fn [[picked-up ring]]
                                         (let [cup (ring current)]
                                           [(conj picked-up cup)
                                            (remove-after ring current)])))
                              (drop 3)
                              first)
        dest (destination (set picked-up) size (dec current))
        ring (reduce #(insert-after %1 dest %2) ring picked-up)]
    (-> state
        (assoc :ring ring)
        (assoc :current (ring current)))))

(defn moves [ring current n]
  (let [state {:current current :ring ring :size (count ring)}]
    (->> state
         (iterate move)
         (drop n)
         first
         :ring)))

(defn seq->ring [s]
  (reduce (fn [m [a b]]
            (assoc m a b))
          {(last s) (first s)}
          (partition 2 1 s)))

(defn ring->vec
  ([ring]
   (ring->vec ring 1))
  ([ring start]
   (->> {:ring ring :current start :vector []}
        (iterate (fn [{:keys [ring current vector]}]
                   {:ring (dissoc ring current)
                    :current (ring current)
                    :vector (conj vector current)}))
        (drop-while #(not-empty (:ring %)))
        first
        :vector)))

(defn part-1 [cups iterations]
  (let [ring (-> cups seq->ring (moves (first cups) iterations))]
    (->> ring
         ring->vec
         (drop 1)
         (apply str))))

(defn part-2 [cups]
  (let [cups (concat cups (range 10 1000001))
        ring (-> cups seq->ring (moves (first cups) 10000000))]
    (->> [[] 1]
         (iterate (fn [[picked-up current]]
                    [(conj picked-up (ring current))
                     (ring current)]))
         (drop 2)
         ffirst
         (reduce *))))
