(ns aoc.y2021.d11
  (:require [clojure.set :as set]
            [clojure.string :as str]
            [net.cgrand.xforms :as x]))

(defn char->int [char]
  (- (int char) 48))

(defn parse-input [input]
  (->> input
       str/split-lines
       (into [] (map #(into [] (map char->int) %)))))

(defn coords []
  (for [row (range 10)
        col (range 10)]
    [row col]))

(defn neighbors [grid [r c]]
  (into []
    (x/for [rd %
            cd (range -1 2)
            :when (not= 0 rd cd)
            :let [neighbor [(+ r rd) (+ c cd)]]
            :when (get-in grid neighbor)]
      neighbor)
    (range -1 2)))

(defn step
  ([grid]
   (step grid (zipmap (coords) (repeat 1)) #{}))
  ([grid updates burst]
   (if (seq updates)
     (let [grid (reduce-kv (fn [grid pos amt]
                             (update-in grid pos #(mod (min (+ % amt) 10) 10)))
                           grid
                           updates)
           bursting (into #{}
                          (comp
                            (filter (comp zero? (partial get-in grid)))
                            (remove burst))
                          (keys updates))
           burst (set/union burst bursting)
           updates (into {}
                         (comp
                           (mapcat (partial neighbors grid))
                           (x/by-key identity x/count))
                         bursting)
           updates (reduce dissoc updates burst)]
       (recur grid updates burst))
     grid)))

(defn count-flashes [grid]
  (->> grid
       (into []
             (comp
               (mapcat identity)
               (filter zero?)))
       count))

(defn part-1 [input]
  (let [grid (parse-input input)]
    (->> {:grid grid :flashes 0}
         (iterate (fn [state]
                    (let [grid (step (:grid state))]
                      (-> state
                          (assoc :grid grid)
                          (update :flashes + (count-flashes grid))))))
         (drop 100)
         first
         :flashes)))

(defn part-2 [input]
  (let [grid (parse-input input)]
    (->> grid
         (iterate step)
         (take-while #(< (count-flashes %) 100))
         count)))
