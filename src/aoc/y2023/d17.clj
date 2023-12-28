(ns aoc.y2023.d17
  (:require
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv (comp (partial mapv #(- (int %) 48))
                   seq))))

(range (dec 0) (inc 0))

(defn neighbors [grid [row col]]
  (for [dr (range -1 2)
        dc (range -1 2)
        ; orthogonal neighbors only (and not self)
        :when (or (and (zero? dr) (not (zero? dc)))
                  (and (zero? dc) (not (zero? dr))))
        :let [r (+ row dr)
              c (+ col dc)]
        ; make sure neighbors are on grid
        :when (and (< -1 r (count grid))
                   (< -1 c (count (nth grid r))))]
    [r c]))

(defn filter-straight-line
  ([{came-from :came-from :as state} max-dist start-node]
   (filter-straight-line state max-dist start-node false false (came-from start-node)))
  ([{came-from :came-from :as state} max-dist [start-row start-col :as start-node] row-turned? col-turned? [row col :as node]]
   (cond
     (nil? row)
     true

     (and row-turned? col-turned?)
     true

     (zero? max-dist)
     false

     :else
     (recur state
            (dec max-dist)
            start-node
            (not= row start-row)
            (not= col start-col)
            (came-from node)))))

(defn a*-step [& {:keys [f-score fringe g-score goal grid h] :as state}]
  (let [node (->> fringe (sort-by f-score) first)]
    (if (= node goal)
      (assoc state :at-goal? true)
      (let [nbrs (neighbors grid node)
            state' (reduce (fn [st n]
                             (let [d (get-in grid n)
                                   g (+ (g-score node) d)]
                               (if (and (< g (g-score n Long/MAX_VALUE))
                                        (filter-straight-line (assoc-in state [:came-from n] node)
                                                              3
                                                              n))
                                 (-> st
                                     (assoc-in [:came-from n] node)
                                     (assoc-in [:g-score n] g)
                                     (assoc-in [:f-score n] (+ g (h n)))
                                     (update :fringe conj n))
                                 st)))
                           state
                           nbrs)]
        (-> state'
            (update :fringe disj node))))))

(defn dist [[row-a col-a] [row-b col-b]]
  (+ (abs (- row-b row-a)) (abs (- col-b col-a))))

(defn reconstruct-path [{:keys [came-from] :as state} path]
  (if-let [x (get came-from (peek path))]
    (recur state (conj path x))
    (vec (reverse path))))

(defn render-path [{:keys [came-from grid] :as state} start]
  (let [path (set (reconstruct-path state [start]))]
    (doseq [row (range (count grid))]
      (doseq [col (range (count (nth grid row)))]
        (if (contains? path [row col])
          (print \#)
          (print (get-in grid [row col]))))
      (println))))

(defn a* [& {:keys [start goal] :as state}]
  (let [;h (comp (partial * 3) (partial dist goal))
        h (partial dist goal)
        h-cmp (fn [h [row-a col-a :as a] [row-b col-b :as b]]
                (let [dist-cmp (compare (h a) (h b))]
                  (if (zero? dist-cmp)
                    (let [row-cmp (compare row-a row-b)]
                      (if (zero? row-cmp)
                        (compare col-a col-b)
                        row-cmp))
                    dist-cmp)))
        state (-> state
                  (assoc :fringe #{start})
                  (assoc :came-from {})
                  (assoc :g-score {start 0})
                  (assoc :f-score {start (h start)})
                  (assoc :h h)
                  (assoc :h-cmp h-cmp)
                  (assoc :visited #{}))
        state (->> state
                   (iterate a*-step)
                   #_(drop 5)
                   (drop-while #(not (:at-goal? %)))
                   first)]
    #_(:came-from state)
    #_(doseq [n (:fringe state)]
        (println :n n :came-from-n (reconstruct-path state [n])))
    #_(into {} (map #(vector % (get-in state [:f-score %])) (:fringe state)))
    #_(reconstruct-path state [goal])
    (render-path state goal)
    (transduce
      (comp
        (drop 1)
        (map #(get-in (:grid state) % 0)))
      +
      (reconstruct-path state [goal]))))

(defn part-1 [input]
  (let [city (parse-input input)]
    (a* :grid city
        :start [0 0]
        :goal [(dec (count city)) (dec (count (first city)))])))

(defn part-2 [input])

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2023 17 "example")]
    (part-1 in))

  (filter-straight-line {:came-from {[3 3] [3 2]
                                     [3 2] [3 1]
                                     [3 1] [3 0]
                                     [3 0] nil

                                     [6 6] [6 5]
                                     [6 5] [5 5]
                                     [5 5] [5 4]}}
                        2
                        [3 3]))
