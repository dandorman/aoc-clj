(ns aoc.y2022.d24
  (:require
    [clojure.string :as str]
    [dom-top.core :refer [loopr]]))

(defn parse-input [input]
  (let [lines (->> input
                   str/split-lines
                   (drop 1)
                   butlast
                   (mapv #(->> % seq (drop 1) butlast (into []))))
        blizzards (loopr [blizzards {}]
                         [row (range (count lines))
                          col (range (count (nth lines row)))]
                         (let [pos [row col]
                               c (get-in lines pos)]
                           (case c
                             \. (recur blizzards)
                             \< (recur (assoc blizzards pos {:left 1}))
                             \> (recur (assoc blizzards pos {:right 1}))
                             \^ (recur (assoc blizzards pos {:up 1}))
                             \v (recur (assoc blizzards pos {:down 1})))))
        height (count lines)
        width (count (first lines))]
    {:blizzards blizzards
     :height height
     :width width
     :start [-1 0]
     :goal [height (dec width)]}))

(defn move-blizzards [{:keys [blizzards height width] :as state}]
  (assoc
    state
    :blizzards
    (loopr [blizzards' {}]
           [[pos dir->num] blizzards
            [dir num] dir->num]
           (case dir
             :left (let [pos' (update pos 1 (comp #(mod % width) dec))]
                     (recur (update-in blizzards' [pos' :left] (fnil + 0))))
             :right (let [pos' (update pos 1 (comp #(mod % width) inc))]
                      (recur (update-in blizzards' [pos' :right] (fnil + 0))))
             :down (let [pos' (update pos 0 (comp #(mod % height) inc))]
                     (recur (update-in blizzards' [pos' :down] (fnil + 0))))
             :up (let [pos' (update pos 0 (comp #(mod % height) dec))]
                   (recur (update-in blizzards' [pos' :up] (fnil + 0))))))))

(defn move-expedition [{:keys [blizzards height width start goal]} [row col :as expedition]]
  (filter (fn [[row col :as move]]
            (or (= move start)
                (= move goal)
                (and (<= 0 row (dec height))
                     (<= 0 col (dec width))
                     (not (contains? blizzards move)))))
          [[(dec row) col]
           [(inc row) col]
           [row (dec col)]
           [row (inc col)]
           expedition]))

(defn move-expeditions [{:keys [expeditions] :as state}]
  (assoc state :expeditions (into #{}
                                  (mapcat (partial move-expedition state))
                                  expeditions)))

(defn move [state]
  (-> state
      move-blizzards
      move-expeditions))

(defn render [{:keys [blizzards expeditions height width]}]
  (doseq [r (range -1 (inc height))]
    (doseq [c (range -1 (inc width))]
      (cond
        (contains? expeditions [r c])
        (print \E)

        (= r -1)
        (if (zero? c)
          (print \.)
          (print \#))

        (= r height)
        (if (= c (dec width))
          (print \.)
          (print \#))

        (or (= c -1) (= c width))
        (print \#)

        (contains? blizzards [r c])
        (let [blizzards-at (get blizzards [r c])]
          (if (< 1 (count blizzards-at))
            (print (count blizzards-at))
            (print
              (case (key (first blizzards-at))
                :left \<
                :right \>
                :up \^
                :down \v))))

        :else
        (print \.)))
    (println)))

(defn reached-goal? [{:keys [expeditions goal]}]
  (contains? expeditions goal))

(defn reach-goal [{:keys [height width] :as state} & {:as opts}]
  (let [start (get opts :start [-1 0])
        goal (get opts :goal [height (dec width)])
        state (assoc state :start start :goal goal :expeditions #{start})]
    (->> state
         (iterate move)
         (take-while (complement reached-goal?)))))

(defn part-1 [input]
  (->> input
       parse-input
       reach-goal
       count))

(defn part-2 [input]
  (let [{:keys [start goal] :as state} (parse-input input)
        there (reach-goal state)
        back (-> there last move (reach-goal :start goal :goal start))
        there-again (-> back last move (reach-goal :start start :goal goal))]
    (transduce (map count) + [there back there-again])))
