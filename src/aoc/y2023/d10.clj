(ns aoc.y2023.d10
  (:require
    [clojure.string :as str]))
;;
;; parse input
;;

(defn starting-location [grid]
  (reduce-kv (fn [_ idx row]
               (when-let [col (->> row
                                   (keep-indexed (fn [idx x]
                                                   (when (= x \S) idx)))
                                   first)]
                 (reduced [idx col])))
             nil
             grid))

(defn north [grid [row col]]
  (get-in grid [(dec row) col]))

(defn south [grid [row col]]
  (get-in grid [(inc row) col]))

(defn east [grid [row col]]
  (get-in grid [row (inc col)]))

(defn west [grid [row col]]
  (get-in grid [row (dec col)]))

(defn replace-pipe [grid location]
  (let [[n s e w] ((juxt north south east west) grid location)
        north? (#{\| \7 \F} n)
        south? (#{\| \L \J} s)
        east? (#{\- \J \7} e)
        west? (#{\- \L \F} w)]
    (assert (= 2 (count (keep identity [north? south? east? west?]))))
    (cond
      (and north? south?) (assoc-in grid location \|)
      (and north? east?)  (assoc-in grid location \L)
      (and north? west?)  (assoc-in grid location \J)
      (and south? east?)  (assoc-in grid location \F)
      (and south? west?)  (assoc-in grid location \7)
      (and east? west?)   (assoc-in grid location \-))))

(defn parse-input [input]
  (let [grid (mapv vec (str/split-lines input))
        start (starting-location grid)
        grid (replace-pipe grid start)]
    {:grid grid
     :start start}))

;;
;; utils
;;

(defn initial-heading [{:keys [grid start]}]
  (case (get-in grid start)
    \| :north
    \- :east
    \L :north
    \J :north
    \7 :west
    \F :east))

(defn render [{:keys [grid inner pipes]}]
  (doseq [r (range (count grid))]
    (doseq [c (range (count (nth grid r)))]
      (let [location [r c]]
        (cond
          (contains? inner location)
          (print \I)

          (contains? pipes location)
          #_(print (get-in grid location))
          (print (get {\| \┃
                       \- \━
                       \L \┗
                       \J \┛
                       \7 \┓
                       \F \┏}
                      (get-in grid location)))

          :else
          (print \O))))
    (println)))

;;
;; part 1
;;


(case [1 3]
  [1 2] :whee
  :boo)

(defn move [{:keys [heading] :as state}]
  (case heading
    :north (update-in state [:location 0] dec)
    :south (update-in state [:location 0] inc)
    :east (update-in state [:location 1] inc)
    :west (update-in state [:location 1] dec)))

(defn new-heading [{:keys [grid heading location] :as state}]
  (let [pipe (get-in grid location)
        heading' (case [heading pipe]
                   [:north \7] :west
                   [:north \F] :east
                   [:south \L] :east
                   [:south \J] :west
                   [:east \J] :north
                   [:east \7] :south
                   [:west \L] :north
                   [:west \F] :south
                   heading)]
    (assoc state :heading heading')))

(defn step [state]
  (-> state move new-heading (update :steps inc)))

(defn part-1 [input]
  (let [{:keys [grid start] :as state} (parse-input input)
        state (-> state
                  (assoc :location start)
                  (assoc :heading (initial-heading state))
                  (assoc :steps 0))
        steps (->> state
                   (iterate step)
                   (filter #(= (:location %) (:start %)))
                   (drop 1)
                   first
                   :steps)]
    (/ steps 2)))

;;
;; part 2
;;

(defn gather-step [state]
  (let [{:keys [location] :as state'} (-> state move new-heading)]
    (update state' :pipes conj location)))

(defn gather [state]
  (->> state
       (iterate gather-step)
       (filter #(= (:location %) (:start %)))
       (drop 1)
       first))

(defn inside? [{:keys [grid pipes]} [row col]]
  (loop [row row
         cnt 0]
    (if (neg? row)
      (odd? cnt)
      (let [[a b] (map #(or (get-in grid (pipes [row %])) \.) [(dec col) col])
            ab (str a b)]
        (if (or (= b \-) (#{"LJ" "-J" "F7" "L7" "-7" "FJ"} ab))
          (recur (dec row) (inc cnt))
          (recur (dec row) cnt))))))

(defn inner [{:keys [grid pipes] :as state}]
  (into #{}
        (for [row (range (count grid))
              col (range (count (nth grid row)))
              :let [location [row col]]
              :when (not (contains? pipes location))
              :when (inside? state location)]
          location)))

(defn part-2 [input]
  (let [{:keys [grid start] :as state} (parse-input input)
        state (-> state
                  (assoc :location start)
                  (assoc :heading (initial-heading state))
                  (assoc :pipes #{start})
                  gather)
        state (assoc state :inner (inner state))]
    (count (:inner state))))
